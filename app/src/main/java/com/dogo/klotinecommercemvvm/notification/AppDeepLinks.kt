package com.dogo.klotinecommercemvvm.notification

import android.content.Intent
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow

// pedido que hay que abrir (regreso de Mercado Pago o toque en una notificación)
data class OrderDeepLink(
    val orderId: Long,
    val forAdmin: Boolean,
    val fromPayment: Boolean = false,
    val paymentStatus: String? = null,
    // otra pantalla (chat, devolución, lanzamientos); si viene, se abre en vez del pedido
    val route: String? = null
)

// queda pendiente hasta que la pantalla de inicio del rol correcto lo abre
object AppDeepLinks {

    private val _pending = MutableStateFlow<OrderDeepLink?>(null)
    val pending = _pending.asStateFlow()

    fun post(link: OrderDeepLink) {
        _pending.value = link
    }

    fun consume(link: OrderDeepLink) {
        _pending.compareAndSet(link, null)
    }

    // dievapp://payment?status=success&order=12  o  extras de una notificación
    fun handle(intent: Intent?) {
        intent ?: return
        val data = intent.data
        if (data != null && data.scheme == "dievapp" && data.host == "payment") {
            val orderId = data.getQueryParameter("order")?.toLongOrNull() ?: return
            post(OrderDeepLink(orderId, forAdmin = false, fromPayment = true, paymentStatus = data.getQueryParameter("status")))
            return
        }
        val route = intent.getStringExtra(AppNotifications.EXTRA_ROUTE)
        if (route != null) {
            val admin = intent.getStringExtra(AppNotifications.EXTRA_AUDIENCE) == "admin"
            post(OrderDeepLink(0, forAdmin = admin, route = route))
            intent.removeExtra(AppNotifications.EXTRA_ROUTE)
            return
        }
        val orderId = intent.getLongExtra(AppNotifications.EXTRA_ORDER_ID, -1L)
        if (orderId > 0) {
            val admin = intent.getStringExtra(AppNotifications.EXTRA_AUDIENCE) == "admin"
            post(OrderDeepLink(orderId, forAdmin = admin))
            // que no se vuelva a abrir al recrear la actividad
            intent.removeExtra(AppNotifications.EXTRA_ORDER_ID)
        }
    }
}

// avisa a las pantallas abiertas que un pedido cambió (llegó un push)
object OrderEvents {
    private val _changes = MutableSharedFlow<Long>(extraBufferCapacity = 8)
    val changes = _changes.asSharedFlow()

    fun notifyChanged(orderId: Long) {
        _changes.tryEmit(orderId)
    }
}

// devoluciones por revisar (admin): pestaña Gestión y tarjeta Devoluciones
object ReturnBadges {
    private val _pending = MutableStateFlow(0)
    val pending = _pending.asStateFlow()

    fun set(value: Int) {
        _pending.value = value.coerceAtLeast(0)
    }
}

// mensajes de soporte sin leer (barra inferior y bandeja del admin)
object SupportBadges {
    private val _unread = MutableStateFlow(0)
    val unread = _unread.asStateFlow()

    fun set(value: Int) {
        _unread.value = value.coerceAtLeast(0)
    }

    fun bump() {
        _unread.value = _unread.value + 1
    }
}
