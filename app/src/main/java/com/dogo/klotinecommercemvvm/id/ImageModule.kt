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
    fun provideImageLoader(@ApplicationContext context: Context): ImageLoader {
        val debuggable = (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0

        val httpClient = OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            //todas las imágenes salen del mismo host; el límite por defecto (5) serializa las listas
            .dispatcher(Dispatcher().apply { maxRequestsPerHost = 8 })
            .build()

        return ImageLoader.Builder(context)
            .components {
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
