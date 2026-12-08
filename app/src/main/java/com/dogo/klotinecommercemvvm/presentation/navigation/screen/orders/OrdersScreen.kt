package com.dogo.klotinecommercemvvm.presentation.navigation.screen.orders

// rutas compartidas por cliente y admin (cada uno las registra en su NavHost)
sealed class OrdersScreen(val route: String) {

    object detail : OrdersScreen(
        "orders/detail/{$ARG_ORDER_ID}?$ARG_ADMIN={$ARG_ADMIN}&$ARG_FROM_PAYMENT={$ARG_FROM_PAYMENT}&$ARG_STATUS={$ARG_STATUS}"
    ) {
        fun pass(orderId: Long, admin: Boolean, fromPayment: Boolean = false, status: String? = null) =
            "orders/detail/$orderId?$ARG_ADMIN=$admin&$ARG_FROM_PAYMENT=$fromPayment&$ARG_STATUS=${status.orEmpty()}"
    }

    object settings : OrdersScreen("profile/settings")

    // solo cliente: deseos, vistos y por calificar
    object myLists : OrdersScreen("profile/lists")

    companion object {
        const val ARG_ORDER_ID = "order_id"
        const val ARG_ADMIN = "admin"
        const val ARG_FROM_PAYMENT = "from_payment"
        const val ARG_STATUS = "status"
    }
}
