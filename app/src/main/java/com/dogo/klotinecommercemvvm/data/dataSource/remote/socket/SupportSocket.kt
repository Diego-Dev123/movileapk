package com.dogo.klotinecommercemvvm.data.dataSource.remote.socket

import com.dogo.klotinecommercemvvm.core.Config
import com.dogo.klotinecommercemvvm.domain.model.SupportEvent
import com.google.gson.Gson
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import javax.inject.Inject
import javax.inject.Singleton

// conexión en tiempo real del chat; se abre mientras alguna pantalla la usa y se reconecta sola
@Singleton
class SupportSocket @Inject constructor(baseClient: OkHttpClient) {

    // el interceptor de la app añade el JWT (Authorization) al handshake
    private val client = baseClient.newBuilder().pingInterval(25, TimeUnit.SECONDS).build()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val gson = Gson()
    private val users = AtomicInteger(0)
    private var socket: WebSocket? = null
    private var retryJob: Job? = null
    private var attempt = 0

    private val _events = MutableSharedFlow<SupportEvent>(extraBufferCapacity = 64)
    val events: SharedFlow<SupportEvent> = _events

    private val _connected = MutableStateFlow(false)
    val connected: StateFlow<Boolean> = _connected

    @Synchronized
    fun acquire() {
        if (users.incrementAndGet() == 1) open()
    }

    @Synchronized
    fun release() {
        if (users.decrementAndGet() <= 0) {
            users.set(0)
            retryJob?.cancel()
            socket?.close(1000, null)
            socket = null
            _connected.value = false
        }
    }

    fun typing(conversationId: Long) {
        socket?.send("""{"type":"typing","conversation_id":$conversationId}""")
    }

    @Synchronized
    private fun open() {
        val url = Config.WS_URL + "ws/support"
        socket = client.newWebSocket(Request.Builder().url(url).build(), object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                attempt = 0
                _connected.value = true
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                runCatching { gson.fromJson(text, SupportEvent::class.java) }.getOrNull()?.let { _events.tryEmit(it) }
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) = lost(webSocket)

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) = lost(webSocket)
        })
    }

    private fun lost(ws: WebSocket) {
        if (ws != socket) return
        _connected.value = false
        if (users.get() <= 0) return
        // reintento con espera creciente (1, 2, 4… hasta 30 s)
        val wait = (1000L shl attempt.coerceAtMost(5)).coerceAtMost(30_000L)
        attempt++
        retryJob?.cancel()
        retryJob = scope.launch {
            delay(wait)
            synchronized(this@SupportSocket) { if (users.get() > 0) open() }
        }
    }
}
