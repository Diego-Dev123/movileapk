package com.dogo.klotinecommercemvvm.notification

import com.dogo.klotinecommercemvvm.presentation.navigation.screen.postsale.PostSaleScreen
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

// el backend manda mensajes solo de datos: aquí se arma la notificación con el tono elegido
@AndroidEntryPoint
class DievMessagingService : FirebaseMessagingService() {

    @Inject lateinit var registrar: PushTokenRegistrar

    override fun onNewToken(token: String) {
        registrar.register(token)
    }

    override fun onMessageReceived(message: RemoteMessage) {
        val data = message.data
        val title = data["title"] ?: message.notification?.title ?: return
        val body = data["body"] ?: message.notification?.body ?: ""
        val orderId = data["order_id"]?.toLongOrNull()

        val audience = data["audience"] ?: "client"
        // el vigilante de pedidos no vuelve a avisar este cambio
        val status = when (data["type"]) {
            "ORDER_PAID" -> "EMPACANDO"
            "ORDER_SHIPPED" -> "EN_CAMINO"
            "ORDER_DELIVERED" -> "ENTREGADO"
            "ORDER_READY_PICKUP" -> "LISTO_RECOGER"
            else -> null
        }
        val admin = audience == "admin"
        // pantalla que abre la notificación cuando no es un pedido
        val route = when (data["type"]) {
            "SUPPORT_MESSAGE" -> {
                SupportBadges.bump()
                val conversation = data["conversation_id"]?.toLongOrNull() ?: 0L
                if (admin) PostSaleScreen.support(conversation = conversation) else PostSaleScreen.support()
            }
            "RETURN_CREATED", "RETURN_APPROVED", "RETURN_REJECTED", "RETURN_REFUND_FAILED" ->
                data["return_id"]?.toLongOrNull()?.let { PostSaleScreen.returnDetail(it) }
            "PRODUCT_LAUNCH" -> PostSaleScreen.LAUNCHES
            else -> null
        }
        if (orderId != null && status != null) OrderStatusStore(this).put(audience, orderId, status)
        // el aviso de "volvió" se envía una sola vez: se quita la suscripción
        if (data["type"] == "BACK_IN_STOCK") data["product_id"]?.toLongOrNull()?.let { UserLists.setAlert(it, false) }

        AppNotifications.show(this, title, body, if (route != null) null else orderId, audience, route)
        // si la app está abierta, las listas y el detalle se recargan
        orderId?.let { OrderEvents.notifyChanged(it) }
    }
}
