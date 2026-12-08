package com.dogo.klotinecommercemvvm.presentation.screens.client.shoppingBag

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dogo.klotinecommercemvvm.domain.model.ShoppingBagProduct
import com.dogo.klotinecommercemvvm.domain.useCase.shoppingBag.ShoppingBagUseCase
import com.dogo.klotinecommercemvvm.domain.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

// carrito del backend: precios con IVA de hoy y cantidades guardadas en la BD de la cuenta
@HiltViewModel
class ClientShoppingBagViewModel @Inject constructor(
    private val shoppingBagUseCase: ShoppingBagUseCase
): ViewModel() {

    var shoppingBag by mutableStateOf<List<ShoppingBagProduct>>(emptyList())
        private set

    var totalPrice by mutableStateOf(0.0)
        private set

    // primera carga desde el backend
    var loading by mutableStateOf(true)
        private set

    // producto que se está actualizando (deshabilita sus botones)
    var updating by mutableStateOf<String?>(null)
        private set

    private val _messages = Channel<String>(Channel.BUFFERED)
    val messages = _messages.receiveAsFlow()

    init {
        viewModelScope.launch {
            shoppingBagUseCase.findAll().collect {
                shoppingBag = it
                totalPrice = it.sumOf { p -> p.price * p.quantity }
                loading = false
            }
        }
    }

    fun addItem(product: ShoppingBagProduct) {
        if (product.available != null && product.quantity >= product.available) {
            viewModelScope.launch { _messages.send("Solo hay ${product.available} unidades de ${product.name}") }
            return
        }
        change(product, product.quantity + 1)
    }

    fun substracItem(product: ShoppingBagProduct) {
        if (product.quantity > 1) change(product, product.quantity - 1)
    }

    fun deleteItem(id: String) = viewModelScope.launch {
        updating = id
        shoppingBagUseCase.delete(id)
        updating = null
    }

    private fun change(product: ShoppingBagProduct, quantity: Int) = viewModelScope.launch {
        if (updating != null) return@launch
        updating = product.id
        val result = shoppingBagUseCase.add(product.copy(quantity = quantity))
        if (result is Resource.Failure) _messages.send(result.message)
        updating = null
    }
}
