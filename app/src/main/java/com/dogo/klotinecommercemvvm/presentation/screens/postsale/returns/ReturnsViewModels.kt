package com.dogo.klotinecommercemvvm.presentation.screens.postsale.returns

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dogo.klotinecommercemvvm.domain.model.CreateReturnRequest
import com.dogo.klotinecommercemvvm.domain.model.ReturnLineRequest
import com.dogo.klotinecommercemvvm.domain.model.ReturnReason
import com.dogo.klotinecommercemvvm.domain.model.ReturnRequest
import com.dogo.klotinecommercemvvm.domain.model.ReturnStatus
import com.dogo.klotinecommercemvvm.domain.model.Returnable
import com.dogo.klotinecommercemvvm.domain.useCase.postsale.PostSaleUseCases
import com.dogo.klotinecommercemvvm.domain.util.Resource
import com.dogo.klotinecommercemvvm.notification.OrderEvents
import com.dogo.klotinecommercemvvm.presentation.navigation.screen.postsale.PostSaleScreen
import com.dogo.klotinecommercemvvm.presentation.util.uploadableImage
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

sealed interface ReturnEvent {
    data class Message(val text: String, val error: Boolean = false) : ReturnEvent
    data class Created(val id: Long) : ReturnEvent
}

const val MAX_EVIDENCES = 4

// ---------- solicitud nueva (cliente) ----------
@HiltViewModel
class ReturnCreateViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val postSale: PostSaleUseCases,
    @ApplicationContext private val context: Context
) : ViewModel() {
    val orderId: Long = savedStateHandle.get<String>(PostSaleScreen.ARG_ORDER)?.toLongOrNull() ?: 0L

    var returnable by mutableStateOf<Resource<Returnable>?>(null)
        private set
    val quantities = mutableStateMapOf<Long, Int>()
    var reason by mutableStateOf<ReturnReason?>(null)
    var description by mutableStateOf("")
    val photos = mutableStateListOf<Uri>()
    var sending by mutableStateOf(false)
        private set
    var showErrors by mutableStateOf(false)
        private set

    private val _events = Channel<ReturnEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init { load() }

    fun load() = viewModelScope.launch {
        returnable = Resource.Loading
        returnable = postSale.returnable(orderId)
    }

    val selectedCount: Int get() = quantities.values.sum()
    val descriptionError: String?
        get() = if (reason?.needsDetail == true && description.trim().length < 10) "Cuéntanos qué pasó (mínimo 10 caracteres)" else null

    fun addPhotos(uris: List<Uri>) {
        uris.take(MAX_EVIDENCES - photos.size).forEach { if (it !in photos) photos.add(it) }
    }

    fun submit() = viewModelScope.launch {
        if (sending) return@launch
        showErrors = true
        val r = reason
        if (selectedCount == 0) { _events.send(ReturnEvent.Message("Elige al menos un producto", true)); return@launch }
        if (r == null) { _events.send(ReturnEvent.Message("Elige el motivo", true)); return@launch }
        if (descriptionError != null) return@launch
        sending = true
        val request = CreateReturnRequest(
            orderId = orderId,
            reason = r.name,
            description = description.trim().ifBlank { null },
            items = quantities.filter { it.value > 0 }.map { ReturnLineRequest(it.key, it.value) }
        )
        when (val created = postSale.createReturn(request)) {
            is Resource.Success -> {
                // las fotos se suben después; si alguna falla la solicitud ya existe y se puede reintentar desde el detalle
                var failed = 0
                photos.forEach { uri ->
                    val file = withContext(Dispatchers.IO) { uploadableImage(context, uri) }
                    if (file == null || postSale.addEvidence(created.data.id, file) !is Resource.Success) failed++
                    file?.delete()
                }
                OrderEvents.notifyChanged(orderId)
                _events.send(ReturnEvent.Message(if (failed == 0) "Solicitud enviada. Te avisaremos cuando la revisemos" else "Solicitud enviada, pero $failed foto(s) no se subieron"))
                _events.send(ReturnEvent.Created(created.data.id))
            }
            is Resource.Failure -> _events.send(ReturnEvent.Message(created.message, true))
            Resource.Loading -> Unit
        }
        sending = false
    }
}

// ---------- listado (cliente: las suyas; admin: todas con filtro) ----------
@HiltViewModel
class ReturnsListViewModel @Inject constructor(private val postSale: PostSaleUseCases) : ViewModel() {
    var admin = false
        private set
    var filter by mutableStateOf<ReturnStatus?>(ReturnStatus.SOLICITADA)
        private set
    var returns by mutableStateOf<Resource<List<ReturnRequest>>?>(null)
        private set
    private var started = false

    fun start(admin: Boolean) {
        if (started) return
        started = true
        this.admin = admin
        if (!admin) filter = null
        load()
    }

    fun select(status: ReturnStatus?) {
        if (filter == status) return
        filter = status
        load()
    }

    fun load(silent: Boolean = false) = viewModelScope.launch {
        if (!silent || returns !is Resource.Success) returns = Resource.Loading
        val r = if (admin) postSale.allReturns(filter?.name) else postSale.myReturns()
        if (r is Resource.Success || returns !is Resource.Success) returns = r
    }
}

// ---------- detalle (cliente: evidencias; admin: aprobar / rechazar) ----------
@HiltViewModel
class ReturnDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val postSale: PostSaleUseCases,
    @ApplicationContext private val context: Context
) : ViewModel() {
    val returnId: Long = savedStateHandle.get<String>(PostSaleScreen.ARG_ID)?.toLongOrNull() ?: 0L

    var detail by mutableStateOf<Resource<ReturnRequest>?>(null)
        private set
    var working by mutableStateOf(false)
        private set
    var showApprove by mutableStateOf(false)
    var showReject by mutableStateOf(false)

    private val _events = Channel<ReturnEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init { load() }

    fun load(silent: Boolean = false) = viewModelScope.launch {
        if (!silent || detail !is Resource.Success) detail = Resource.Loading
        val r = postSale.returnDetail(returnId)
        if (r is Resource.Success || detail !is Resource.Success) detail = r
    }

    fun addEvidence(uris: List<Uri>) = viewModelScope.launch {
        if (working) return@launch
        working = true
        var last: Resource<ReturnRequest>? = null
        uris.forEach { uri ->
            val file = withContext(Dispatchers.IO) { uploadableImage(context, uri) }
            if (file != null) {
                last = postSale.addEvidence(returnId, file)
                file.delete()
                (last as? Resource.Failure)?.let { _events.send(ReturnEvent.Message(it.message, true)) }
            }
        }
        (last as? Resource.Success)?.let {
            detail = it
            _events.send(ReturnEvent.Message("Evidencia agregada"))
        }
        working = false
    }

    fun approve(amount: Double?, restock: Boolean, note: String) = resolve("Devolución aprobada y reembolso enviado") {
        postSale.approve(returnId, amount, restock, note)
    }

    fun reject(note: String) = resolve("Devolución rechazada") { postSale.reject(returnId, note) }

    private fun resolve(ok: String, call: suspend () -> Resource<ReturnRequest>) = viewModelScope.launch {
        if (working) return@launch
        working = true
        val r = call()
        working = false
        when (r) {
            is Resource.Success -> {
                detail = r
                showApprove = false
                showReject = false
                OrderEvents.notifyChanged(r.data.orderId)
                val status = r.data.returnStatus
                _events.send(
                    if (status == ReturnStatus.REEMBOLSO_FALLIDO)
                        ReturnEvent.Message("Aprobada, pero Mercado Pago no procesó el reembolso. Reintenta más tarde", true)
                    else ReturnEvent.Message(ok)
                )
            }
            is Resource.Failure -> {
                _events.send(ReturnEvent.Message(r.message, true))
                load(silent = true)
            }
            Resource.Loading -> Unit
        }
    }
}
