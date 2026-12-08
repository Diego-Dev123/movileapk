package com.dogo.klotinecommercemvvm.presentation.screens.client.address.form.components.map

import android.content.Context
import android.os.Looper
import android.util.Log
import com.dogo.klotinecommercemvvm.core.Config
import com.dogo.klotinecommercemvvm.data.dataSource.local.dataStore.AuthDataStore
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import okhttp3.Cache
import okhttp3.Dispatcher
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import org.maplibre.android.MapLibre
import org.maplibre.android.module.http.HttpRequestUtil
import java.io.File
import java.net.URLEncoder
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Inicialización única de MapLibre. El mapa base se pide al backend (/geo/maps/...), que agrega la clave de
 * Geoapify: la APK no la contiene. Las solicitudes del mapa llevan el token de la sesión, como el resto de la API.
 *
 * Rendimiento:
 *  - el cliente del mapa sale del de la API (`newBuilder`): comparte la conexión HTTP/2 ya abierta con el backend,
 *    así el mapa no paga un nuevo saludo TCP + TLS;
 *  - hasta 20 solicitudes simultáneas al backend (como el cliente por defecto de MapLibre; OkHttp limita a 5);
 *  - caché HTTP en disco: [prewarm] deja listos estilo, íconos y fuentes antes de abrir el formulario.
 */
object MapLibreSetup {

    private const val TAG = "MapLibreSetup"
    private const val HTTP_CACHE_BYTES = 25L * 1024 * 1024
    private const val MAX_REQUESTS_PER_HOST = 20

    // estilo osm-bright de Geoapify, servido y reescrito por el backend
    val STYLE_URL: String = Config.BASE_URL + "geo/maps/v1/styles/osm-bright/style.json"

    @Volatile
    private var initialized = false

    @Volatile
    private var client: OkHttpClient? = null
    private val prewarmed = AtomicBoolean(false)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface MapEntryPoint {
        fun authDataStore(): AuthDataStore
        fun apiHttpClient(): OkHttpClient
    }

    /** Debe llamarse en el hilo principal (MapLibre carga su biblioteca nativa aquí). */
    fun ensureInitialized(context: Context) {
        if (initialized) return
        synchronized(this) {
            if (initialized) return
            val app = context.applicationContext
            MapLibre.getInstance(app)
            HttpRequestUtil.setOkHttpClient(httpClient(app))
            // sin URLs en logcat
            HttpRequestUtil.setLogEnabled(false)
            HttpRequestUtil.setPrintRequestUrlOnFailure(false)
            initialized = true
        }
    }

    /**
     * Prepara el mapa antes de que se abra el formulario de dirección (lista de direcciones, carrito): inicializa
     * MapLibre y descarga a la caché HTTP el estilo, los íconos y las fuentes que toda apertura necesita. Una sola
     * vez por proceso; si la caché está vigente no sale ninguna solicitud a la red. No pide teselas: dependen de
     * dónde se abra el mapa y no se gastan consultas que quizá nadie use.
     */
    fun prewarm(context: Context) {
        val app = context.applicationContext
        if (Looper.myLooper() == Looper.getMainLooper()) ensureInitialized(app)
        if (!prewarmed.compareAndSet(false, true)) return
        scope.launch {
            val ok = runCatching { prefetchStyleResources(app) }
                .onFailure { Log.w(TAG, "Precarga del mapa omitida: ${it.javaClass.simpleName}") }
                .getOrDefault(false)
            if (!ok) prewarmed.set(false) // sin sesión o sin red: se reintenta la próxima vez
        }
    }

    private suspend fun prefetchStyleResources(context: Context): Boolean {
        val entry = EntryPointAccessors.fromApplication(context, MapEntryPoint::class.java)
        if (entry.authDataStore().getData().first().token.isNullOrBlank()) return false
        val http = httpClient(context)
        val style = withContext(Dispatchers.IO) { fetch(http, STYLE_URL) } ?: return false
        val json = JSONObject(style)

        val urls = mutableListOf<String>()
        json.optString("sprite").takeIf { it.isNotBlank() }?.let { sprite ->
            // MapLibre pide @2x en pantallas de alta densidad (casi todos los teléfonos)
            val suffix = if (context.resources.displayMetrics.density > 1f) "@2x" else ""
            urls += "$sprite$suffix.json"
            urls += "$sprite$suffix.png"
        }
        json.optString("glyphs").takeIf { it.contains("{fontstack}") }?.let { glyphs ->
            fontStacks(json).forEach { stack ->
                urls += glyphs.replace("{fontstack}", encodeFontStack(stack)).replace("{range}", "0-255")
            }
        }
        withContext(Dispatchers.IO) { urls.map { url -> async { fetch(http, url) } }.awaitAll() }
        return true
    }

    // familias usadas por las capas de texto ("Noto Sans Regular", ...)
    private fun fontStacks(style: JSONObject): Set<String> {
        val stacks = linkedSetOf<String>()
        val layers = style.optJSONArray("layers") ?: return stacks
        for (i in 0 until layers.length()) {
            val fonts = layers.optJSONObject(i)?.optJSONObject("layout")?.optJSONArray("text-font") ?: continue
            val names = (0 until fonts.length()).map { fonts.opt(it) }
            if (names.isNotEmpty() && names.all { it is String }) stacks += names.joinToString(",")
        }
        return stacks
    }

    // misma codificación que MapLibre al armar la URL de glifos (espacio %20, coma %2C)
    private fun encodeFontStack(stack: String): String =
        URLEncoder.encode(stack, "UTF-8").replace("+", "%20")

    private fun fetch(http: OkHttpClient, url: String): String? =
        http.newCall(Request.Builder().url(url).build()).execute().use { response ->
            if (response.isSuccessful) response.body?.string() else null
        }

    private fun httpClient(context: Context): OkHttpClient {
        client?.let { return it }
        synchronized(this) {
            client?.let { return it }
            val entry = EntryPointAccessors.fromApplication(context.applicationContext, MapEntryPoint::class.java)
            return mapHttpClient(entry.apiHttpClient(), entry.authDataStore(), context.applicationContext)
                .also { client = it }
        }
    }

    // agrega el token solo hacia el backend y no lo escribe en el log
    private fun mapHttpClient(api: OkHttpClient, dataStore: AuthDataStore, context: Context): OkHttpClient {
        val backendHost = Config.BASE_URL.toHttpUrl().host
        return api.newBuilder()
            .apply {
                // los interceptores de la API (cabeceras del dispositivo, cierre de sesión por 401) no aplican al mapa
                interceptors().clear()
                networkInterceptors().clear()
            }
            .dispatcher(Dispatcher().apply { maxRequestsPerHost = MAX_REQUESTS_PER_HOST })
            .cache(Cache(File(context.cacheDir, "map-http"), HTTP_CACHE_BYTES))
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
