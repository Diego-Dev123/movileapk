package com.dogo.klotinecommercemvvm.presentation.screens.client.address.form.components.map

import android.content.Context
import com.dogo.klotinecommercemvvm.core.Config
import com.dogo.klotinecommercemvvm.data.dataSource.local.dataStore.AuthDataStore
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import org.maplibre.android.MapLibre
import org.maplibre.android.module.http.HttpRequestUtil
import java.util.concurrent.TimeUnit

/**
 * Inicialización única de MapLibre. El mapa base se pide al backend (/geo/maps/...), que agrega la clave de
 * Geoapify: la APK no la contiene. Las solicitudes del mapa llevan el token de la sesión, como el resto de la API.
 */
object MapLibreSetup {

    // estilo osm-bright de Geoapify, servido y reescrito por el backend
    val STYLE_URL: String = Config.BASE_URL + "geo/maps/v1/styles/osm-bright/style.json"

    @Volatile
    private var initialized = false

    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface MapEntryPoint {
        fun authDataStore(): AuthDataStore
    }

    fun ensureInitialized(context: Context) {
        if (initialized) return
        synchronized(this) {
            if (initialized) return
            val app = context.applicationContext
            MapLibre.getInstance(app)
            val dataStore = EntryPointAccessors.fromApplication(app, MapEntryPoint::class.java).authDataStore()
            HttpRequestUtil.setOkHttpClient(mapHttpClient(dataStore))
            // sin URLs en logcat
            HttpRequestUtil.setLogEnabled(false)
            HttpRequestUtil.setPrintRequestUrlOnFailure(false)
            initialized = true
        }
    }

    // cliente propio: agrega el token solo hacia el backend y no lo escribe en el log
    private fun mapHttpClient(dataStore: AuthDataStore): OkHttpClient {
        val backendHost = Config.BASE_URL.toHttpUrl().host
        return OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .addInterceptor { chain ->
                val request = chain.request()
                if (request.url.host != backendHost) return@addInterceptor chain.proceed(request)
                val token = runBlocking { dataStore.getData().first().token }
                val authorized = if (token.isNullOrBlank()) request
                else request.newBuilder().header("Authorization", token).build()
                chain.proceed(authorized)
            }
            .build()
    }
}
