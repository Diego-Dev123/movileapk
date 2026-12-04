package com.dogo.klotinecommercemvvm.presentation.screens.client.detail

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dogo.klotinecommercemvvm.domain.model.Product
import com.dogo.klotinecommercemvvm.domain.model.ShoppingBagProduct
import com.dogo.klotinecommercemvvm.domain.useCase.shoppingBag.ShoppingBagUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ClientProductDetailViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val shoppingBagUseCase: ShoppingBagUseCase
): ViewModel() {

    var data = savedStateHandle.get<String>("product")

    var product = Product.fromJson(data!!)

    var quantity by mutableStateOf(0)
        private set

    var price by mutableStateOf(0.0)
        private set

    init {
        getShoppingBagProduct()
    }

    fun add() {
        quantity = quantity +1

        price = product.price * quantity
    }

    fun remove() {
        if (quantity> 0){
            quantity = quantity -1
            price = product.price * quantity
        }
    }

    fun getShoppingBagProduct () = viewModelScope.launch {
        val result = shoppingBagUseCase.findById(product.id ?:"")

        quantity = result?.quantity ?: 0
        price = product.price * quantity
    }

    fun saveItem() = viewModelScope.launch {

        if (quantity > 0) {
            val shoppingBagProduct = ShoppingBagProduct(
                id = product.id ?:"",
                name = product.name,
                price = product.price,
                image1 = product.image1 ?:"",
                idCategory = product.idCategory,
                quantity = quantity
            )
            shoppingBagUseCase.add(shoppingBagProduct)
        }

    }


    //solo las fotos que existen: con una sola imagen ya no aparece una segunda página vacía;
    //si no hay ninguna se deja una página en blanco para mostrar el estado "Sin imagen"
    var productImages = listOfNotNull(product.image1, product.image2)
        .filter { it.isNotBlank() }
        .ifEmpty { listOf("") }
}