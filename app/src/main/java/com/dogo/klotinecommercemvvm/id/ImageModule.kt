package com.dogo.klotinecommercemvvm.id

import android.content.Context
import android.content.pm.ApplicationInfo
import android.util.Log
import coil3.EventListener
import coil3.ImageLoader
import coil3.annotation.ExperimentalCoilApi
import coil3.disk.DiskCache
import coil3.memory.MemoryCache
import coil3.network.DeDupeConcurrentRequestStrategy
import coil3.network.HttpException
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import coil3.request.ErrorResult
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import coil3.intercept.Interceptor
import coil3.request.ImageResult
import com.dogo.klotinecommercemvvm.core.Config
import com.dogo.klotinecommercemvvm.data.dataSource.local.dataStore.AuthDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.Dispatcher
import okhttp3.OkHttpClient
import okio.Path.Companion.toOkioPath
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ImageModule {

    private const val TAG = "ImageDebug"
    private const val MEMORY_CACHE_PERCENT = 0.20
    private const val DISK_CACHE_BYTES = 100L * 1024 * 1024

    @OptIn(ExperimentalCoilApi::class)
    @Provides
    @Singleton
    fun provideImageLoader(@ApplicationContext context: Context, authDataStore: AuthDataStore): ImageLoader {
        val debuggable = (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0

        val httpClient = OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            //todas las imágenes salen del mismo host; el límite por defecto (5) serializa las listas
            .dispatcher(Dispatcher().apply { maxRequestsPerHost = 8 })
            // imágenes privadas (chat, devoluciones): el backend exige el JWT; nunca se envía a otros hosts
            .addInterceptor { chain ->
                val request = chain.request()
                if (!isPrivateImage(request.url)) return@addInterceptor chain.proceed(request)
                val token = runBlocking { authDataStore.getData().first().token }
                chain.proceed(
                    if (token.isNullOrBlank()) request
                    else request.newBuilder().header("Authorization", token).build()
                )
            }
            .build()

        return ImageLoader.Builder(context)
            .components {
                add(UserScopedPrivateCache(authDataStore))
                add(
                    OkHttpNetworkFetcherFactory(
                        callFactory = { httpClient },
                        concurrentRequestStrategy = { DeDupeConcurrentRequestStrategy() }
                    )
                )
            }
            .memoryCache {
                MemoryCache.Builder()
                    .maxSizePercent(context, MEMORY_CACHE_PERCENT)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(context.cacheDir.resolve("image_cache").toOkioPath())
                    .maxSizeBytes(DISK_CACHE_BYTES)
                    .build()
            }
            .apply { if (debuggable) eventListener(ImageLogListener) }
            .build()
    }

    private val backendHost: String by lazy { Config.BASE_URL.toHttpUrl().host }
    private val PRIVATE_PATH = Regex("^/(uploads|thumbs/[a-z]+)/(support|returns)/")

    private fun isPrivateImage(url: HttpUrl): Boolean =
        url.host == backendHost && PRIVATE_PATH.containsMatchIn(url.encodedPath)

    /**
     * Las imágenes privadas se guardan en caché (memoria y disco) con una clave que incluye el usuario:
     * otra cuenta en el mismo celular no puede leer la caché privada de la anterior.
     */
    private class UserScopedPrivateCache(private val authDataStore: AuthDataStore) : Interceptor {
        override suspend fun intercept(chain: Interceptor.Chain): ImageResult {
            val request = chain.request
            val url = (request.data as? String)?.let { runCatching { it.toHttpUrl() }.getOrNull() }
            if (url == null || !isPrivateImage(url)) return chain.proceed()
            val userId = authDataStore.getData().first().user?.id ?: 0L
            val key = "u$userId:$url"
            val scoped = request.newBuilder().memoryCacheKey(key).diskCacheKey(key).build()
            return chain.withRequest(scoped).proceed()
        }
    }

    private object ImageLogListener : EventListener() {
        override fun onSuccess(request: ImageRequest, result: SuccessResult) {
            Log.d(TAG, "OK origen=${result.dataSource} url=${request.data}")
        }

        override fun onError(request: ImageRequest, result: ErrorResult) {
            val error = result.throwable
            val http = (error as? HttpException)?.response?.code
            Log.w(
                TAG,
                "FALLO url=${request.data} http=${http ?: "-"} causa=${error::class.simpleName}: ${error.message}"
            )
        }
    }
}
