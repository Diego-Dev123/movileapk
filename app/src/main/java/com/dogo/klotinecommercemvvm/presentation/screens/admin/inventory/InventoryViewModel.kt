package com.dogo.klotinecommercemvvm.presentation.screens.admin.inventory

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dogo.klotinecommercemvvm.domain.model.AdjustStockRequest
import com.dogo.klotinecommercemvvm.domain.model.InventoryItem
import com.dogo.klotinecommercemvvm.domain.model.InventoryMovement
import com.dogo.klotinecommercemvvm.domain.useCase.store.StoreUseCases
import com.dogo.klotinecommercemvvm.domain.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class InventoryViewModel @Inject constructor(private val store: StoreUseCases) : ViewModel() {

    var items by mutableStateOf<Resource<List<InventoryItem>>?>(null)
        private set
    var onlyLow by mutableStateOf(false)
        private set
    var query by mutableStateOf("")

    // producto en edición y su historial
    var editing by mutableStateOf<InventoryItem?>(null)
    var movements by mutableStateOf<Resource<List<InventoryMovement>>?>(null)
        private set
    var saving by mutableStateOf(false)
        private set

    private val _messages = Channel<String>(Channel.BUFFERED)
    val messages = _messages.receiveAsFlow()

    init {
        load()
    }

    fun load() = viewModelScope.launch {
        items = Resource.Loading
        items = store.inventory(onlyLow)
    }

    fun toggleLow() {
        onlyLow = !onlyLow
        load()
    }

    fun open(item: InventoryItem) {
        editing = item
        movements = Resource.Loading
        viewModelScope.launch { movements = store.movements(item.id) }
    }

    // ENTRADA suma; AJUSTE fija el conteo físico
    fun adjust(type: String, quantity: Int?, reason: String, threshold: Int?) = viewModelScope.launch {
        val item = editing ?: return@launch
        if (quantity == null) {
            _messages.send("Escribe una cantidad")
            return@launch
        }
        saving = true
        when (val r = store.adjust(item.id, AdjustStockRequest(type, quantity, reason.ifBlank { null }, threshold))) {
            is Resource.Success -> {
                _messages.send(if (type == "ENTRADA") "Se agregaron $quantity unidades al stock" else "Conteo actualizado")
                editing = null
                load()
            }
            is Resource.Failure -> _messages.send(r.message)
            else -> Unit
        }
        saving = false
    }
}
