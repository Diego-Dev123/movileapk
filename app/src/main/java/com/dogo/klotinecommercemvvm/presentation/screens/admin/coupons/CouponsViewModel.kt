package com.dogo.klotinecommercemvvm.presentation.screens.admin.coupons

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dogo.klotinecommercemvvm.domain.model.Category
import com.dogo.klotinecommercemvvm.domain.model.Coupon
import com.dogo.klotinecommercemvvm.domain.useCase.categories.CategoriesUseCase
import com.dogo.klotinecommercemvvm.domain.useCase.store.StoreUseCases
import com.dogo.klotinecommercemvvm.domain.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CouponsViewModel @Inject constructor(
    private val store: StoreUseCases,
    private val categoriesUseCase: CategoriesUseCase
) : ViewModel() {

    var coupons by mutableStateOf<Resource<List<Coupon>>?>(null)
        private set
    var categories by mutableStateOf<List<Category>>(emptyList())
        private set

    // cupón abierto en el formulario (id null = nuevo)
    var editing by mutableStateOf<Coupon?>(null)
    var saving by mutableStateOf(false)
        private set

    // mensaje + si es error (el admin ve en rojo por qué no se guardó)
    private val _messages = Channel<Pair<String, Boolean>>(Channel.BUFFERED)
    val messages = _messages.receiveAsFlow()

    init {
        load()
        viewModelScope.launch {
            val result = categoriesUseCase.getCategories().first { it !is Resource.Loading }
            if (result is Resource.Success) categories = result.data
        }
    }

    fun load() = viewModelScope.launch {
        coupons = Resource.Loading
        coupons = store.coupons()
    }

    fun save(coupon: Coupon) = viewModelScope.launch {
        saving = true
        when (val r = store.saveCoupon(coupon)) {
            is Resource.Success -> {
                _messages.send((if (coupon.id == null) "Cupón ${coupon.code} creado" else "Cupón ${coupon.code} actualizado") to false)
                editing = null
                load()
            }
            is Resource.Failure -> _messages.send(r.message to true)
            else -> Unit
        }
        saving = false
    }

    fun toggleActive(coupon: Coupon) = save(coupon.copy(active = !coupon.active))

    fun delete(coupon: Coupon) = viewModelScope.launch {
        val id = coupon.id ?: return@launch
        when (val r = store.deleteCoupon(id)) {
            is Resource.Success -> { _messages.send("Cupón ${coupon.code} eliminado" to false); editing = null; load() }
            is Resource.Failure -> _messages.send(r.message to true)
            else -> Unit
        }
    }
}
