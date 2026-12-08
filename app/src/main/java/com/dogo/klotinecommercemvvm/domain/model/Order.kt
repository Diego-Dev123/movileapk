package com.dogo.klotinecommercemvvm.domain.model

import com.google.gson.annotations.SerializedName

// pedido tal como lo devuelve el backend; listas nulas por si Gson no las encuentra
data class Order(
    @SerializedName("id") val id: Long,
    @SerializedName("id_user") val idUser: Long? = null,
    @SerializedName("status") val status: String? = null,
    @SerializedName("total") val total: Double? = null,
    // desglose congelado al comprar (null en pedidos viejos)
    @SerializedName("subtotal") val subtotal: Double? = null,
    @SerializedName("tax_total") val taxTotal: Double? = null,
    @SerializedName("discount_total") val discountTotal: Double? = null,
    @SerializedName("coupon_code") val couponCode: String? = null,
    @SerializedName("reserved_until") val reservedUntil: String? = null,
    @SerializedName("carrier") val carrier: String? = null,
    @SerializedName("tracking_number") val trackingNumber: String? = null,
    @SerializedName("payment_url") val paymentUrl: String? = null,
    @SerializedName("address") val address: Address? = null,
    // ENVIO o RECOGIDA
    @SerializedName("delivery_method") val deliveryMethod: String? = null,
    @SerializedName("pickup_point") val pickupPoint: PickupPoint? = null,
    // solo llega al dueño del pedido
    @SerializedName("pickup_code") val pickupCode: String? = null,
    @SerializedName("ready_at") val readyAt: String? = null,
    @SerializedName("refunded_total") val refundedTotal: Double? = null,
    @SerializedName("client") val client: OrderClient? = null,
    @SerializedName("products") val products: List<OrderProduct>? = null,
    @SerializedName("payment") val payment: OrderPayment? = null,
    @SerializedName("paid_at") val paidAt: String? = null,
    @SerializedName("shipped_at") val shippedAt: String? = null,
    @SerializedName("delivered_at") val deliveredAt: String? = null,
    @SerializedName("created_at") val createdAt: String? = null
) {
    val orderStatus: OrderStatus get() = OrderStatus.from(status)
    val isPickup: Boolean get() = deliveryMethod == "RECOGIDA"

    // contenido del QR que el admin escanea al entregar
    val pickupQrPayload: String? get() = pickupCode?.let { "DIEVAPP:PICKUP:$id:$it" }

    // comprobante solo con pago confirmado
    val hasConfirmedPayment: Boolean
        get() = payment?.status in setOf("approved", "refunded", "partially_refunded") && paidAt != null

    // total del backend; en pedidos viejos se calcula
    val totalValue: Double
        get() = total ?: products.orEmpty().sumOf { it.unitPrice * (it.quantity ?: 0) }
}

data class OrderProduct(
    @SerializedName("product") val product: Product? = null,
    @SerializedName("quantity") val quantity: Long? = null,
    @SerializedName("price") val price: Double? = null,
    @SerializedName("tax_rate") val taxRate: Double? = null,
    @SerializedName("discount") val discount: Double? = null
) {
    val unitPrice: Double get() = price ?: product?.price ?: 0.0
}

data class OrderClient(
    @SerializedName("id") val id: Long? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("lastname") val lastname: String? = null,
    @SerializedName("email") val email: String? = null,
    @SerializedName("phone") val phone: String? = null
) {
    val fullName: String get() = listOfNotNull(name, lastname).joinToString(" ")
}

// comprobante de Mercado Pago
data class OrderPayment(
    @SerializedName("mp_payment_id") val mpPaymentId: Long? = null,
    @SerializedName("status") val status: String? = null,
    @SerializedName("status_detail") val statusDetail: String? = null,
    @SerializedName("payment_method") val paymentMethod: String? = null,
    @SerializedName("payment_type") val paymentType: String? = null,
    @SerializedName("installments") val installments: Int? = null,
    @SerializedName("last_four_digits") val lastFourDigits: String? = null,
    @SerializedName("amount") val amount: Double? = null,
    @SerializedName("currency") val currency: String? = null,
    @SerializedName("payer_email") val payerEmail: String? = null,
    @SerializedName("date_approved") val dateApproved: String? = null,
    @SerializedName("live_mode") val liveMode: Boolean = true,
    @SerializedName("amount_refunded") val amountRefunded: Double? = null,
    @SerializedName("created_at") val createdAt: String? = null
) {
    val isTest: Boolean get() = !liveMode

    val statusLabel: String
        get() = when (status) {
            "approved" -> "Aprobado"
            "pending", "in_process", "authorized" -> "En proceso"
            "rejected" -> "Rechazado"
            "cancelled" -> "Cancelado"
            "refunded" -> "Reembolsado"
            "partially_refunded" -> "Reembolso parcial"
            "charged_back" -> "Contracargo"
            else -> status ?: "-"
        }

    val methodLabel: String
        get() {
            val type = when (paymentType) {
                "credit_card" -> "Tarjeta de crédito"
                "debit_card" -> "Tarjeta débito"
                "ticket" -> "Efectivo"
                "bank_transfer" -> "Transferencia (PSE)"
                "account_money" -> "Dinero en Mercado Pago"
                else -> paymentType ?: "Mercado Pago"
            }
            val card = lastFourDigits?.let { " •••• $it" } ?: ""
            val brand = paymentMethod?.replaceFirstChar { it.uppercase() }?.let { " ($it)" } ?: ""
            return type + brand + card
        }
}

enum class OrderStatus(val label: String) {
    PENDIENTE_PAGO("Pendiente de pago"),
    EMPACANDO("Empacando"),
    EN_CAMINO("En camino"),
    LISTO_RECOGER("Listo para recoger"),
    ENTREGADO("Entregado"),
    REEMBOLSADO("Reembolsado"),
    // no se pagó antes de vencer la reserva de stock
    CANCELADO("Cancelado"),
    DESCONOCIDO("Pagado");

    companion object {
        // PAGADO (pedidos viejos) se muestra como empacando
        fun from(raw: String?): OrderStatus = when (raw?.uppercase()) {
            "PENDIENTE_PAGO" -> PENDIENTE_PAGO
            "EMPACANDO", "PAGADO" -> EMPACANDO
            "EN_CAMINO" -> EN_CAMINO
            "LISTO_RECOGER" -> LISTO_RECOGER
            "ENTREGADO" -> ENTREGADO
            "REEMBOLSADO" -> REEMBOLSADO
            "CANCELADO" -> CANCELADO
            else -> DESCONOCIDO
        }
    }
}

data class UpdateOrderStatusRequest(
    @SerializedName("status") val status: String,
    @SerializedName("carrier") val carrier: String? = null,
    @SerializedName("tracking_number") val trackingNumber: String? = null
)

data class NotificationTokenRequest(
    @SerializedName("token") val token: String
)
