package com.dogo.klotinecommercemvvm.presentation.screens.postsale.support

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dogo.klotinecommercemvvm.data.dataSource.remote.socket.SupportSocket
import com.dogo.klotinecommercemvvm.domain.model.SupportMessage
import com.dogo.klotinecommercemvvm.domain.useCase.postsale.PostSaleUseCases
import com.dogo.klotinecommercemvvm.domain.util.Resource
import com.dogo.klotinecommercemvvm.notification.SupportBadges
import com.dogo.klotinecommercemvvm.presentation.navigation.screen.postsale.PostSaleScreen
import com.dogo.klotinecommercemvvm.presentation.util.uploadableImage
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class SupportChatViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val postSale: PostSaleUseCases,
    private val socket: SupportSocket,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val argConversation = savedStateHandle.get<Long>(PostSaleScreen.ARG_CONVERSATION) ?: 0L
    // admin: abre la conversación de un cliente; cliente: la suya
    val admin = argConversation > 0
    val title: String = savedStateHandle.get<String>(PostSaleScreen.ARG_NAME)?.takeIf { it.isNotBlank() }
        ?: if (admin) "Cliente" else "Soporte Dievapp"

    // pedido del que se habla (se adjunta al primer mensaje)
    var orderRef by mutableStateOf((savedStateHandle.get<Long>(PostSaleScreen.ARG_ORDER) ?: 0L).takeIf { it > 0 })
        private set

    var conversationId by mutableStateOf<Long?>(argConversation.takeIf { it > 0 })
        private set
    val messages = mutableStateListOf<SupportMessage>()
    var state by mutableStateOf<Resource<Unit>?>(Resource.Loading)
        private set
    var draft by mutableStateOf("")
    var sending by mutableStateOf(false)
        private set
    var loadingOlder by mutableStateOf(false)
        private set
    private var noMoreOlder = false
    var otherTyping by mutableStateOf(false)
        private set
    val connected = socket.connected

    private val _errors = Channel<String>(Channel.BUFFERED)
    val errors = _errors.receiveAsFlow()
    private var typingJob: Job? = null
    private var lastTypingSent = 0L

    init {
        socket.acquire()
        load()
        viewModelScope.launch {
            socket.events.collect { e ->
                val id = conversationId ?: return@collect
                if (e.conversationId != id) return@collect
                when (e.type) {
                    "message" -> e.message?.let { m ->
                        add(m)
                        if (isMine(m).not()) {
                            otherTyping = false
                            postSale.markRead(id)
                        }
                    }
                    "read" -> if (e.fromAdmin != null && e.fromAdmin != admin) {
                        // el otro lado leyó: mis mensajes quedan como leídos
                        val now = "leído"
                        messages.indices.forEach { i ->
                            val m = messages[i]
                            if (isMine(m) && m.readAt == null) messages[i] = m.copy(readAt = now)
                        }
                    }
                    "typing" -> if (e.fromAdmin != null && e.fromAdmin != admin) {
                        otherTyping = true
                        typingJob?.cancel()
                        typingJob = launch { delay(3500); otherTyping = false }
                    }
                }
            }
        }
    }

    fun isMine(m: SupportMessage) = !m.system && m.fromAdmin == admin

    fun load() = viewModelScope.launch {
        state = Resource.Loading
        val id = conversationId ?: when (val r = postSale.myConversation()) {
            is Resource.Success -> r.data.id.also { conversationId = it }
            is Resource.Failure -> { state = r; return@launch }
            Resource.Loading -> return@launch
        }
        when (val r = postSale.messages(id)) {
            is Resource.Success -> {
                messages.clear()
                messages.addAll(r.data.sortedBy { it.id })
                noMoreOlder = r.data.size < 40
                state = Resource.Success(Unit)
                postSale.markRead(id)
                if (!admin) SupportBadges.set(0) else refreshUnread()
            }
            is Resource.Failure -> state = r
            Resource.Loading -> Unit
        }
    }

    private suspend fun refreshUnread() {
        (postSale.unread() as? Resource.Success)?.let { SupportBadges.set(it.data.count.toInt()) }
    }

    fun loadOlder() = viewModelScope.launch {
        val id = conversationId ?: return@launch
        if (loadingOlder || noMoreOlder || messages.isEmpty()) return@launch
        loadingOlder = true
        val r = postSale.messages(id, before = messages.first().id)
        loadingOlder = false
        if (r is Resource.Success) {
            if (r.data.isEmpty()) noMoreOlder = true
            val known = messages.map { it.id }.toHashSet()
            messages.addAll(0, r.data.filter { it.id !in known }.sortedBy { it.id })
        }
    }

    private fun add(m: SupportMessage) {
        if (messages.none { it.id == m.id }) messages.add(m)
    }

    fun onDraftChange(text: String) {
        draft = text.take(2000)
        val id = conversationId ?: return
        val now = System.currentTimeMillis()
        if (text.isNotBlank() && now - lastTypingSent > 2500) {
            lastTypingSent = now
            socket.typing(id)
        }
    }

    fun clearOrderRef() {
        orderRef = null
    }

    fun send() = viewModelScope.launch {
        val id = conversationId ?: return@launch
        val text = draft.trim()
        if (text.isEmpty() || sending) return@launch
        sending = true
        when (val r = postSale.send(id, text, orderRef)) {
            is Resource.Success -> {
                add(r.data)
                draft = ""
                orderRef = null
            }
            is Resource.Failure -> _errors.send(r.message)
            Resource.Loading -> Unit
        }
        sending = false
    }

    fun sendImage(uri: Uri) = viewModelScope.launch {
        val id = conversationId ?: return@launch
        if (sending) return@launch
        sending = true
        val file = withContext(Dispatchers.IO) { uploadableImage(context, uri) }
        if (file == null) {
            _errors.send("No se pudo leer la imagen")
        } else {
            when (val r = postSale.sendImage(id, file, draft.trim().ifBlank { null })) {
                is Resource.Success -> {
                    add(r.data)
                    draft = ""
                }
                is Resource.Failure -> _errors.send(r.message)
                Resource.Loading -> Unit
            }
            file.delete()
        }
        sending = false
    }

    override fun onCleared() {
        socket.release()
    }
}
