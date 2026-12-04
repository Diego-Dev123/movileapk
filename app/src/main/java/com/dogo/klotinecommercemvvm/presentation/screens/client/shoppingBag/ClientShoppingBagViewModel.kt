package com.dogo.klotinecommercemvvm.presentation.screens.client.shoppingBag

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dogo.klotinecommercemvvm.domain.model.ShoppingBagProduct
import com.dogo.klotinecommercemvvm.domain.useCase.shoppingBag.ShoppingBagUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ClientShoppingBagViewModel @Inject constructor(
    private val shoppingBagUseCase: ShoppingBagUseCase
): ViewModel() {

    var shoppingBag by mutableStateOf<List<ShoppingBagProduct>>(emptyList())
        private set

    var totalPrice by mutableStateOf(0.0)
        private set

//    init {
//        getShoppingBag()
//    }
    fun getTotal() {
        totalPrice = 0.0
        shoppingBag.forEach{
            totalPrice = totalPrice + (it.price * it.quantity)
        }
    }

    fun getShoppingBag() = viewModelScope.launch {
        shoppingBagUseCase.findAll().collect(){
            shoppingBag = it
            getTotal()
        }

    }

    fun addItem(shoppingBagProduct: ShoppingBagProduct) = viewModelScope.launch {
        //copy(): si se modifica el mismo objeto, la lista nueva de Room parece igual y la pantalla no se actualiza
        shoppingBagUseCase.add(shoppingBagProduct.copy(quantity = shoppingBagProduct.quantity + 1))
        getTotal()
    }

    fun substracItem(shoppingBagProduct: ShoppingBagProduct) = viewModelScope.launch {
        if (shoppingBagProduct.quantity > 1) {
            shoppingBagUseCase.add(shoppingBagProduct.copy(quantity = shoppingBagProduct.quantity - 1))
            getTotal()
        }
    }

    fun deleteItem(id : String) = viewModelScope.launch {
        shoppingBagUseCase.delete(id)
        getTotal()
    }



}