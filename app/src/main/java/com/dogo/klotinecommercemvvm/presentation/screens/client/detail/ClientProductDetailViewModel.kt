package com.dogo.klotinecommercemvvm.presentation.screens.client.detail

import com.dogo.klotinecommercemvvm.domain.model.ProductReviews
import com.dogo.klotinecommercemvvm.domain.model.ReviewRequest
import com.dogo.klotinecommercemvvm.domain.useCase.engagement.EngagementUseCases
import com.dogo.klotinecommercemvvm.domain.util.Resource
import com.dogo.klotinecommercemvvm.notification.UserLists
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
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
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ClientProductDetailViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val shoppingBagUseCase: ShoppingBagUseCase,
    private val engagement: EngagementUseCases
): ViewModel() {

    private val productId get() = product.id?.toLongOrNull()

    var reviews by mutableStateOf<ProductReviews?>(null)
        private set
    var showReviewDialog by mutableStateOf(false)
    var sendingReview by mutableStateOf(false)
        private set

    fun loadReviews() = viewModelScope.launch {
        val id = productId ?: return@launch
        (engagement.reviews(id) as? Resource.Success)?.let { reviews = it.data }
    }

    // optimista: el corazón cambia ya y se revierte si falla
    fun toggleFavorite(current: Boolean) = viewModelScope.launch {
        val id = productId ?: return@launch
        UserLists.setFavorite(id, !current)
        if (engagement.setFavorite(id, !current) is Resource.Failure) {
            UserLists.setFavorite(id, current)
            _messages.send("No se pudo actualizar tu lista de deseos")
        } else {
            _messages.send(if (current) "Quitado de tu lista de deseos" else "Guardado en tu lista de deseos")
        }
    }

    fun toggleAlert(current: Boolean) = viewModelScope.launch {
        val id = productId ?: return@launch
        when (val r = engagement.setAlert(id, !current)) {
            is Resource.Success -> {
                UserLists.setAlert(id, !current)
                _messages.send(if (current) "Ya no te avisaremos" else "Te avisaremos cuando vuelva")
            }
            is Resource.Failure -> _messages.send(r.message)
            else -> Unit
        }
    }

    fun sendReview(rating: Int, comment: String) = viewModelScope.launch {
        val id = productId ?: return@launch
        sendingReview = true
        when (val r = engagement.createReview(ReviewRequest(id, rating, comment.ifBlank { null }))) {
            is Resource.Success -> { showReviewDialog = false; _messages.send("¡Gracias por tu reseña!"); loadReviews() }
            is Resource.Failure -> _messages.send(r.message)
            else -> Unit
        }
        sendingReview = false
    }

    var data = savedStateHandle.get<String>("product")

    var product = Product.fromJson(data!!)

    var quantity by mutableStateOf(0)
        private set

    var price by mutableStateOf(0.0)
        private set

    // alerta al tocar "Agregar"
    private val _messages = Channel<String>(Channel.BUFFERED)
    val messages = _messages.receiveAsFlow()

    init {
        getShoppingBagProduct()
        loadReviews()
        // historial local de vistos (sin duplicados)
        viewModelScope.launch { engagement.addRecentView(product) }
    }

    fun add() {
        // no más de lo disponible en bodega
        if (quantity >= product.maxQuantity) {
            viewModelScope.launch {
                _messages.send(if (product.isSoldOut) "Producto agotado" else "Solo hay ${product.maxQuantity} disponibles")
            }
            return
        }
        quantity = quantity +1

        price = product.salePrice * quantity
    }

    fun remove() {
        if (quantity> 0){
            quantity = quantity -1
            price = product.salePrice * quantity
        }
    }

    fun getShoppingBagProduct () = viewModelScope.launch {
        val result = shoppingBagUseCase.findById(product.id ?:"")

        quantity = (result?.quantity ?: 0).coerceAtMost(product.maxQuantity)
        price = product.salePrice * quantity
    }

    fun saveItem() = viewModelScope.launch {

        if (product.isComingSoon) {
            _messages.send("Este producto aún no está a la venta")
        } else if (product.isSoldOut) {
            _messages.send("Producto agotado")
        } else if (quantity > 0) {
            val shoppingBagProduct = ShoppingBagProduct(
                id = product.id ?:"",
                name = product.name,
                price = product.salePrice,
                image1 = product.image1 ?:"",
                idCategory = product.idCategory,
                quantity = quantity
            )
            when (val result = shoppingBagUseCase.add(shoppingBagProduct)) {
                is com.dogo.klotinecommercemvvm.domain.util.Resource.Failure -> _messages.send(result.message)
                else -> _messages.send(
                    if (quantity == 1) "${product.name} agregado al carrito"
                    else "${product.name} x$quantity agregado al carrito"
                )
            }
        } else {
            _messages.send("Elige la cantidad con el botón +")
        }

    }


    //solo las fotos que existen: con una sola imagen ya no aparece una segunda página vacía;
    //si no hay ninguna se deja una página en blanco para mostrar el estado "Sin imagen"
    var productImages = listOfNotNull(product.image1, product.image2)
        .filter { it.isNotBlank() }
        .ifEmpty { listOf("") }
}