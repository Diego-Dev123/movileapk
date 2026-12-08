package com.dogo.klotinecommercemvvm.presentation.screens.orders.list

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dogo.klotinecommercemvvm.domain.model.Order
import com.dogo.klotinecommercemvvm.domain.model.OrderStatus
import com.dogo.klotinecommercemvvm.domain.useCase.auth.AuthUseCase
import com.dogo.klotinecommercemvvm.domain.useCase.orders.OrdersUseCase
import com.dogo.klotinecommercemvvm.domain.util.Resource
import com.dogo.klotinecommercemvvm.notification.OrderEvents
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class OrderFilter(val label: String, private val statuses: Set<OrderStatus>?) {
    POR_EMPACAR("Por empacar", setOf(OrderStatus.EMPACANDO, OrderStatus.DESCONOCIDO)),
    EN_CAMINO("En camino", setOf(OrderStatus.EN_CAMINO)),
    POR_RECOGER("Por recoger", setOf(OrderStatus.LISTO_RECOGER)),
    ENTREGADOS("Entregados", setOf(OrderStatus.ENTREGADO)),
    REEMBOLSADOS("Reembolsados", setOf(OrderStatus.REEMBOLSADO)),
    SIN_PAGAR("Sin pagar", setOf(OrderStatus.PENDIENTE_PAGO, OrderStatus.CANCELADO)),
    TODOS("Todos", null);

    fun matches(order: Order) = statuses == null || order.orderStatus in statuses
}

@HiltViewModel
class OrdersListViewModel @Inject constructor(
    private val ordersUseCase: OrdersUseCase,
    private val authUseCase: AuthUseCase
) : ViewModel() {

    var ordersResponse by mutableStateOf<Resource<List<Order>>?>(null)
        private set

    var refreshing by mutableStateOf(false)
        private set

    var filter by mutableStateOf(OrderFilter.TODOS)

    private val _errors = Channel<String>(Channel.BUFFERED)
    val errors = _errors.receiveAsFlow()

    private var admin = false
    private var started = false
    private var loadJob: Job? = null

    // el admin entra viendo lo que debe despachar
    fun start(admin: Boolean) {
        if (started) return
        started = true
        this.admin = admin
        filter = if (admin) OrderFilter.POR_EMPACAR else OrderFilter.TODOS
        load()
        viewModelScope.launch {
            OrderEvents.changes.collect { load(silent = true) }
        }
    }

    fun load(silent: Boolean = false) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            if (!silent || ordersResponse !is Resource.Success) ordersResponse = Resource.Loading
            val result = if (admin) {
                ordersUseCase.findAll()
            } else {
                val id = authUseCase.getSessionData().first().user?.id
                ordersUseCase.findByUser(id?.toString() ?: "")
            }
            // al refrescar sin red se conserva la lista y se avisa
            if (result is Resource.Failure && silent && ordersResponse is Resource.Success) {
                _errors.send(result.message)
            } else {
                ordersResponse = result
            }
            refreshing = false
        }
    }

    fun refresh() {
        refreshing = true
        load(silent = true)
    }

    fun count(orders: List<Order>, filter: OrderFilter) = orders.count { filter.matches(it) }
}
