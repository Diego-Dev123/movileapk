package com.dogo.klotinecommercemvvm.domain.model

import com.google.gson.annotations.SerializedName

// ---------- chat de soporte ----------

data class SupportConversation(
    @SerializedName("id") val id: Long,
    @SerializedName("user_id") val userId: Long? = null,
    @SerializedName("user_name") val userName: String? = null,
    @SerializedName("user_image") val userImage: String? = null,
    @SerializedName("last_message") val lastMessage: String? = null,
    @SerializedName("last_message_at") val lastMessageAt: String? = null,
    @SerializedName("unread") val unread: Int = 0,
    @SerializedName("online") val online: Boolean = false
)

data class SupportMessage(
    @SerializedName("id") val id: Long,
    @SerializedName("conversation_id") val conversationId: Long,
    @SerializedName("sender_id") val senderId: Long? = null,
    @SerializedName("from_admin") val fromAdmin: Boolean = false,
    @SerializedName("system") val system: Boolean = false,
    @SerializedName("body") val body: String? = null,
    @SerializedName("image") val image: String? = null,
    @SerializedName("order_id") val orderId: Long? = null,
    @SerializedName("return_id") val returnId: Long? = null,
    @SerializedName("read_at") val readAt: String? = null,
    @SerializedName("created_at") val createdAt: String? = null
)

data class SendSupportMessage(
    @SerializedName("body") val body: String,
    @SerializedName("order_id") val orderId: Long? = null
)

data class UnreadCount(@SerializedName("count") val count: Long = 0)

// lo que llega por WebSocket
data class SupportEvent(
    @SerializedName("type") val type: String,
    @SerializedName("conversation_id") val conversationId: Long? = null,
    @SerializedName("message") val message: SupportMessage? = null,
    @SerializedName("from_admin") val fromAdmin: Boolean? = null
)

// ---------- devoluciones y reembolsos ----------

enum class ReturnReason(val label: String, val needsDetail: Boolean) {
    DEFECTUOSO("Llegó defectuoso o dañado", true),
    EQUIVOCADO("Recibí un producto equivocado", false),
    NO_COINCIDE("No coincide con la descripción", false),
    ARREPENTIMIENTO("Ya no lo quiero (retracto)", false),
    OTRO("Otro motivo", true);

    companion object {
        fun from(raw: String?) = entries.firstOrNull { it.name == raw } ?: OTRO
    }
}

enum class ReturnStatus(val label: String) {
    SOLICITADA("En revisión"),
    APROBADA("Aprobada y reembolsada"),
    RECHAZADA("Rechazada"),
    REEMBOLSO_FALLIDO("Reembolso pendiente");

    companion object {
        fun from(raw: String?) = entries.firstOrNull { it.name == raw } ?: SOLICITADA
    }
}

data class ReturnItem(
    @SerializedName("product_id") val productId: Long,
    @SerializedName("name") val name: String? = null,
    @SerializedName("image") val image: String? = null,
    @SerializedName("quantity") val quantity: Int = 0,
    @SerializedName("unit_paid") val unitPaid: Double? = null
)

data class ReturnRequest(
    @SerializedName("id") val id: Long,
    @SerializedName("order_id") val orderId: Long,
    @SerializedName("user_id") val userId: Long? = null,
    @SerializedName("user_name") val userName: String? = null,
    @SerializedName("status") val status: String? = null,
    @SerializedName("reason") val reason: String? = null,
    @SerializedName("description") val description: String? = null,
    @SerializedName("requested_amount") val requestedAmount: Double? = null,
    @SerializedName("refund_amount") val refundAmount: Double? = null,
    @SerializedName("max_refundable") val maxRefundable: Double? = null,
    @SerializedName("restock") val restock: Boolean = false,
    @SerializedName("admin_note") val adminNote: String? = null,
    @SerializedName("test_mode") val testMode: Boolean = false,
    @SerializedName("items") val items: List<ReturnItem>? = null,
    @SerializedName("evidences") val evidences: List<String>? = null,
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("resolved_at") val resolvedAt: String? = null
) {
    val returnStatus: ReturnStatus get() = ReturnStatus.from(status)
    val returnReason: ReturnReason get() = ReturnReason.from(reason)
}

data class Returnable(
    @SerializedName("order_id") val orderId: Long,
    @SerializedName("eligible") val eligible: Boolean = false,
    @SerializedName("message") val message: String? = null,
    @SerializedName("deadline") val deadline: String? = null,
    @SerializedName("items") val items: List<ReturnItem>? = null
)

data class CreateReturnRequest(
    @SerializedName("order_id") val orderId: Long,
    @SerializedName("reason") val reason: String,
    @SerializedName("description") val description: String?,
    @SerializedName("items") val items: List<ReturnLineRequest>
)

data class ReturnLineRequest(
    @SerializedName("product_id") val productId: Long,
    @SerializedName("quantity") val quantity: Int
)

data class ApproveReturnRequest(
    @SerializedName("amount") val amount: Double?,
    @SerializedName("restock") val restock: Boolean,
    @SerializedName("note") val note: String?
)

data class RejectReturnRequest(@SerializedName("note") val note: String)

data class RefundRequest(
    @SerializedName("amount") val amount: Double,
    @SerializedName("reason") val reason: String
)

data class Refund(
    @SerializedName("id") val id: Long,
    @SerializedName("return_id") val returnId: Long? = null,
    @SerializedName("amount") val amount: Double = 0.0,
    @SerializedName("status") val status: String? = null,
    @SerializedName("reason") val reason: String? = null,
    @SerializedName("test_mode") val testMode: Boolean = false,
    @SerializedName("created_at") val createdAt: String? = null
)

// volver a comprar: estado de cada producto hoy
data class ReorderLine(
    @SerializedName("product") val product: Product,
    @SerializedName("requested_quantity") val requestedQuantity: Int = 0,
    @SerializedName("quantity") val quantity: Int = 0,
    @SerializedName("old_price") val oldPrice: Double? = null,
    @SerializedName("price") val price: Double? = null,
    @SerializedName("state") val state: String = "OK"
)

// ---------- preventas y recogida ----------

data class PickupPoint(
    @SerializedName("id") val id: Long? = null,
    @SerializedName("name") val name: String = "",
    @SerializedName("address") val address: String = "",
    @SerializedName("city") val city: String? = null,
    @SerializedName("lat") val lat: Double? = null,
    @SerializedName("lng") val lng: Double? = null,
    @SerializedName("schedule") val schedule: String? = null,
    @SerializedName("phone") val phone: String? = null,
    @SerializedName("instructions") val instructions: String? = null,
    @SerializedName("active") val active: Boolean = true
)

data class LaunchConfig(
    @SerializedName("launch_at") val launchAt: String? = null,
    @SerializedName("presale_start_at") val presaleStartAt: String? = null,
    @SerializedName("presale_end_at") val presaleEndAt: String? = null,
    @SerializedName("presale_price") val presalePrice: Double? = null,
    @SerializedName("presale_limit") val presaleLimit: Int? = null,
    @SerializedName("presale_ships_at") val presaleShipsAt: String? = null
)

// oferta automática de un producto o categoría; todo null = quitarla
data class OfferConfig(
    @SerializedName("offer_percent") val percent: Double? = null,
    @SerializedName("offer_start_at") val startAt: String? = null,
    @SerializedName("offer_end_at") val endAt: String? = null
)

data class ConfirmPickupRequest(
    @SerializedName("payload") val payload: String? = null,
    @SerializedName("order_id") val orderId: String? = null,
    @SerializedName("code") val code: String? = null
)
