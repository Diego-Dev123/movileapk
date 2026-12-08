package com.dogo.klotinecommercemvvm.domain.model

import com.google.gson.annotations.SerializedName

// ---- inventario (admin) ----
data class InventoryItem(
    @SerializedName("id") val id: Long,
    @SerializedName("name") val name: String = "",
    @SerializedName("image") val image: String? = null,
    @SerializedName("stock") val stock: Int? = null,
    @SerializedName("reserved") val reserved: Int = 0,
    @SerializedName("available") val available: Int? = null,
    @SerializedName("sold") val sold: Int = 0,
    @SerializedName("low_stock_threshold") val lowStockThreshold: Int = 5,
    @SerializedName("stock_status") val stockStatus: String? = null,
    @SerializedName("low") val low: Boolean = false
) {
    val tracked: Boolean get() = stock != null
}

data class InventoryMovement(
    @SerializedName("id") val id: Long,
    @SerializedName("type") val type: String = "",
    @SerializedName("quantity") val quantity: Int = 0,
    @SerializedName("stock_after") val stockAfter: Int? = null,
    @SerializedName("reserved_after") val reservedAfter: Int? = null,
    @SerializedName("reason") val reason: String? = null,
    @SerializedName("id_order") val orderId: Long? = null,
    @SerializedName("created_at") val createdAt: String? = null
) {
    val typeLabel: String
        get() = when (type) {
            "ENTRADA" -> "Entrada"
            "AJUSTE" -> "Ajuste de conteo"
            "RESERVA" -> "Reservado en pedido"
            "LIBERACION" -> "Reserva liberada"
            "VENTA" -> "Venta"
            "DEVOLUCION" -> "Devolución"
            else -> type
        }
}

data class AdjustStockRequest(
    @SerializedName("type") val type: String,
    @SerializedName("quantity") val quantity: Int,
    @SerializedName("reason") val reason: String?,
    @SerializedName("low_stock_threshold") val lowStockThreshold: Int?
)

// ---- cupones ----
data class Coupon(
    @SerializedName("id") val id: Long? = null,
    @SerializedName("code") val code: String = "",
    @SerializedName("description") val description: String? = null,
    @SerializedName("type") val type: String = "PERCENT",
    @SerializedName("value") val value: Double = 0.0,
    @SerializedName("max_discount") val maxDiscount: Double? = null,
    @SerializedName("min_purchase") val minPurchase: Double? = null,
    @SerializedName("max_uses") val maxUses: Int? = null,
    @SerializedName("max_uses_per_user") val maxUsesPerUser: Int? = null,
    @SerializedName("starts_at") val startsAt: String? = null,
    @SerializedName("expires_at") val expiresAt: String? = null,
    @SerializedName("active") val active: Boolean = true,
    @SerializedName("uses") val uses: Long = 0,
    @SerializedName("product_ids") val productIds: List<Long> = emptyList(),
    @SerializedName("category_ids") val categoryIds: List<Long> = emptyList()
) {
    val isPercent: Boolean get() = type == "PERCENT"
}

// ---- configuración de la tienda ----
data class StoreSettings(
    @SerializedName("general_tax_rate") val generalTaxRate: Double? = null,
    @SerializedName("reservation_minutes") val reservationMinutes: Int? = null
)

// ---- cotización del carrito (la calcula el backend) ----
data class QuoteRequest(
    @SerializedName("products") val products: List<CheckoutProduct>,
    @SerializedName("coupon_code") val couponCode: String? = null
)

data class Quote(
    @SerializedName("lines") val lines: List<QuoteLine> = emptyList(),
    @SerializedName("subtotal") val subtotal: Double = 0.0,
    @SerializedName("tax_total") val taxTotal: Double = 0.0,
    @SerializedName("discount_total") val discountTotal: Double = 0.0,
    @SerializedName("total") val total: Double = 0.0,
    @SerializedName("coupon_code") val couponCode: String? = null,
    @SerializedName("coupon_error") val couponError: String? = null
)

data class QuoteLine(
    @SerializedName("id_product") val productId: Long,
    @SerializedName("name") val name: String = "",
    @SerializedName("quantity") val quantity: Long = 0,
    @SerializedName("unit_price") val unitPrice: Double = 0.0,
    @SerializedName("tax_rate") val taxRate: Double = 0.0,
    @SerializedName("discount") val discount: Double = 0.0,
    @SerializedName("total") val total: Double = 0.0,
    @SerializedName("available") val available: Int? = null
)
