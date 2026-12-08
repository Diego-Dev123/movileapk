package com.dogo.klotinecommercemvvm.presentation.screens.orders.detail

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dogo.klotinecommercemvvm.domain.model.ConfirmPickupRequest
import com.dogo.klotinecommercemvvm.domain.model.Order
import com.dogo.klotinecommercemvvm.domain.model.Refund
import com.dogo.klotinecommercemvvm.domain.model.ShoppingBagProduct
import com.dogo.klotinecommercemvvm.domain.useCase.postsale.PostSaleUseCases
import com.dogo.klotinecommercemvvm.domain.model.OrderStatus
import com.dogo.klotinecommercemvvm.domain.model.UpdateOrderStatusRequest
import com.dogo.klotinecommercemvvm.domain.useCase.mercado_pago_checkout_service.MercadoPagoCheckoutUseCases
import com.dogo.klotinecommercemvvm.domain.useCase.orders.OrdersUseCase
import com.dogo.klotinecommercemvvm.domain.useCase.shoppingBag.ShoppingBagUseCase
import com.dogo.klotinecommercemvvm.domain.util.Resource
import com.dogo.klotinecommercemvvm.notification.OrderEvents
import com.dogo.klotinecommercemvvm.presentation.navigation.screen.orders.OrdersScreen
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface OrderDetailEvent {
    data class Success(val message: String) : OrderDetailEvent
    data class Error(val message: String) : OrderDetailEvent
    data class Info(val message: String) : OrderDetailEvent
    data object OpenCart : OrderDetailEvent
}

@HiltViewModel
class OrderDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val ordersUseCase: OrdersUseCase,
    private val checkoutUseCases: MercadoPagoCheckoutUseCases,
    private val shoppingBagUseCase: ShoppingBagUseCase,
    private val postSale: PostSaleUseCases
) : ViewModel() {

    val orderId: Long = savedStateHandle.get<Long>(OrdersScreen.ARG_ORDER_ID) ?: 0L
    val admin: Boolean = savedStateHandle.get<Boolean>(OrdersScreen.ARG_ADMIN) ?: false
    private val fromPayment: Boolean = savedStateHandle.get<Boolean>(OrdersScreen.ARG_FROM_PAYMENT) ?: false
    private val paymentStatus: String? = savedStateHandle.get<String>(OrdersScreen.ARG_STATUS)?.ifBlank { null }

    var orderResponse by mutableStateOf<Resource<Order>?>(null)
        private set

    // cambiando estado o verificando el pago
    var working by mutableStateOf(false)
        private set

    var showShipDialog by mutableStateOf(false)
    var showDeliverDialog by mutableStateOf(false)
    var showReadyDialog by mutableStateOf(false)
    var showPickupDialog by mutableStateOf(false)
    var showRefundDialog by mutableStateOf(false)

    // reembolsos hechos sobre el pedido (devoluciones y manuales)
    var refunds by mutableStateOf<List<Refund>>(emptyList())
        private set

    var reordering by mutableStateOf(false)
        private set

    private val _events = Channel<OrderDetailEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        if (fromPayment) verifyPayment(afterCheckout = true) else load()
        viewModelScope.launch {
            OrderEvents.changes.collect { id -> if (id == orderId) load(silent = true) }
        }
    }

    fun load(silent: Boolean = false) = viewModelScope.launch {
        if (!silent || orderResponse !is Resource.Success) orderResponse = Resource.Loading
        val result = ordersUseCase.findById(orderId)
        if (result is Resource.Success || orderResponse !is Resource.Success) orderResponse = result
        if (result is Resource.Success && result.data.hasConfirmedPayment) loadRefunds()
    }

    private fun loadRefunds() = viewModelScope.launch {
        (postSale.refunds(orderId) as? Resource.Success)?.let { refunds = it.data }
    }

    // admin: el pedido de recogida ya está listo en el punto
    fun markReadyForPickup() {
        updateStatus(UpdateOrderStatusRequest("LISTO_RECOGER"), "Pedido listo para recoger. Se avisó al cliente")
    }

    // admin: entrega en tienda validando el código que muestra el cliente
    fun confirmPickup(code: String) = viewModelScope.launch {
        if (working) return@launch
        working = true
        val result = postSale.confirmPickup(ConfirmPickupRequest(orderId = orderId.toString(), code = code.trim().uppercase()))
        working = false
        when (result) {
            is Resource.Success -> {
                orderResponse = result
                showPickupDialog = false
                OrderEvents.notifyChanged(orderId)
                _events.send(OrderDetailEvent.Success("Entrega confirmada"))
            }
            is Resource.Failure -> _events.send(OrderDetailEvent.Error(result.message))
            Resource.Loading -> Unit
        }
    }

    // admin: reembolso total o parcial por Mercado Pago (fuera de una devolución)
    fun refund(amount: Double, reason: String) = viewModelScope.launch {
        if (working) return@launch
        working = true
        val result = postSale.refund(orderId, amount, reason)
        working = false
        when (result) {
            is Resource.Success -> {
                showRefundDialog = false
                load(silent = true)
                OrderEvents.notifyChanged(orderId)
                _events.send(OrderDetailEvent.Success("Reembolso registrado en Mercado Pago"))
            }
            is Resource.Failure -> _events.send(OrderDetailEvent.Error(result.message))
            Resource.Loading -> Unit
        }
    }

    // vuelve a llenar el carrito con los precios y el stock de hoy
    fun reorder() = viewModelScope.launch {
        if (reordering) return@launch
        reordering = true
        val result = postSale.reorder(orderId)
        reordering = false
        when (result) {
            is Resource.Success -> {
                val lines = result.data.filter { it.quantity > 0 }
                if (lines.isEmpty()) {
                    _events.send(OrderDetailEvent.Error("Ninguno de estos productos está disponible hoy"))
                    return@launch
                }
                // carrito de la cuenta (backend): queda la cantidad disponible de cada producto
                var failed = 0
                lines.forEach { line ->
                    val p = line.product
                    val r = shoppingBagUseCase.add(
                        ShoppingBagProduct(
                            id = p.id.orEmpty(),
                            name = p.name,
                            price = line.price ?: p.salePrice,
                            image1 = p.image1.orEmpty(),
                            idCategory = p.idCategory,
                            quantity = line.quantity
                        )
                    )
                    if (r is Resource.Failure) failed++
                }
                val missing = result.data.size - lines.size
                val adjusted = lines.count { it.quantity < it.requestedQuantity }
                val changed = lines.count { it.oldPrice != null && it.price != null && it.oldPrice != it.price }
                val notes = buildList {
                    if (missing > 0) add("$missing sin stock")
                    if (adjusted > 0) add("$adjusted con menos unidades")
                    if (changed > 0) add("$changed con precio actualizado")
                    if (failed > 0) add("$failed no se pudieron agregar")
                }
                _events.send(
                    OrderDetailEvent.Success(
                        if (notes.isEmpty()) "Productos agregados al carrito"
                        else "Agregados al carrito (" + notes.joinToString(", ") + ")"
                    )
                )
                _events.send(OrderDetailEvent.OpenCart)
            }
            is Resource.Failure -> _events.send(OrderDetailEvent.Error(result.message))
            Resource.Loading -> Unit
        }
    }

    // pregunta a Mercado Pago; tras el checkout reintenta unos segundos porque el pago tarda en aparecer
    fun verifyPayment(afterCheckout: Boolean = false) = viewModelScope.launch {
        if (working) return@launch
        working = true
        if (orderResponse !is Resource.Success) orderResponse = Resource.Loading
        val attempts = if (afterCheckout && paymentStatus != "failure") 4 else 1
        var result: Resource<Order> = Resource.Loading
        for (attempt in 1..attempts) {
            result = checkoutUseCases.syncPayment(orderId)
            val paid = (result as? Resource.Success)?.data?.orderStatus.let { it != null && it != OrderStatus.PENDIENTE_PAGO }
            if (paid || result is Resource.Failure) break
            if (attempt < attempts) delay(2500)
        }
        working = false

        when (result) {
            is Resource.Success -> {
                orderResponse = result
                val order = result.data
                if (order.orderStatus != OrderStatus.PENDIENTE_PAGO) {
                    // pagado: el carrito ya no hace falta
                    if (afterCheckout) shoppingBagUseCase.clear()
                    _events.send(OrderDetailEvent.Success("¡Pago aprobado! Estamos empacando tu pedido"))
                } else if (order.payment?.status == "rejected") {
                    _events.send(OrderDetailEvent.Error("El pago fue rechazado. Puedes intentarlo de nuevo"))
                } else if (afterCheckout || order.payment != null) {
                    _events.send(OrderDetailEvent.Info("Aún no vemos el pago confirmado. Te avisaremos cuando llegue"))
                } else {
                    _events.send(OrderDetailEvent.Info("Este pedido todavía no tiene pago"))
                }
            }
            is Resource.Failure -> {
                if (orderResponse !is Resource.Success) load()
                _events.send(OrderDetailEvent.Error(result.message))
            }
            Resource.Loading -> Unit
        }
    }

    // admin: entregado a la transportadora
    fun markShipped(carrier: String, trackingNumber: String) {
        updateStatus(UpdateOrderStatusRequest("EN_CAMINO", carrier.trim(), trackingNumber.trim()), "Pedido marcado en camino. Se avisó al cliente")
    }

    // admin: el cliente lo recibió
    fun markDelivered() {
        updateStatus(UpdateOrderStatusRequest("ENTREGADO"), "Pedido marcado como entregado. Se avisó al cliente")
    }

    private fun updateStatus(request: UpdateOrderStatusRequest, okMessage: String) = viewModelScope.launch {
        if (working) return@launch
        working = true
        val result = ordersUseCase.updateStatus(orderId, request)
        working = false
        when (result) {
            is Resource.Success -> {
                orderResponse = result
                showShipDialog = false
                showDeliverDialog = false
                showReadyDialog = false
                OrderEvents.notifyChanged(orderId)
                _events.send(OrderDetailEvent.Success(okMessage))
            }
            is Resource.Failure -> _events.send(OrderDetailEvent.Error(result.message))
            Resource.Loading -> Unit
        }
    }
}
