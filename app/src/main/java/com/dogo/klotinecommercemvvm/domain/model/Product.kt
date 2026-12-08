package com.dogo.klotinecommercemvvm.domain.model

import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import java.io.Serializable
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

data class Product(
    @SerializedName("id") val id: String? = null,
    @SerializedName("name")val name: String,
    @SerializedName("description") val description: String,
    @SerializedName("price")val price: Double,
    @SerializedName("image1")val image1: String? = null,
    @SerializedName("image2")val image2: String? = null,
    @SerializedName("id_category")val idCategory: String,
    @SerializedName("imageToUpdate[]")val imageToUpdate: List<Int>? = listOf(),
    // inventario (null = sin control) e impuestos; los calcula el backend
    @SerializedName("available") val available: Int? = null,
    @SerializedName("stock_status") val stockStatus: String? = null,
    @SerializedName("tax_rate") val taxRate: Double? = null,
    @SerializedName("cost_price") val costPrice: Double? = null,
    @SerializedName("stock") val stock: Int? = null,
    @SerializedName("low_stock_threshold") val lowStockThreshold: Int? = null,
    // lanzamiento y preventa (PROXIMAMENTE, PREVENTA o DISPONIBLE)
    @SerializedName("phase") val phase: String? = null,
    @SerializedName("effective_price") val effectivePrice: Double? = null,
    @SerializedName("launch_at") val launchAt: String? = null,
    @SerializedName("presale_start_at") val presaleStartAt: String? = null,
    @SerializedName("presale_end_at") val presaleEndAt: String? = null,
    @SerializedName("presale_price") val presalePrice: Double? = null,
    @SerializedName("presale_limit") val presaleLimit: Int? = null,
    @SerializedName("presale_left") val presaleLeft: Int? = null,
    @SerializedName("presale_ships_at") val presaleShipsAt: String? = null,
    // el backend guarda el precio SIN IVA (price); al cliente se le muestra y cobra con IVA
    @SerializedName("base_price") val basePrice: Double? = null,
    @SerializedName("tax_amount") val taxAmount: Double? = null,
    @SerializedName("applied_tax_rate") val appliedTaxRate: Double? = null,
    @SerializedName("price_with_tax") val priceWithTax: Double? = null,
    // oferta automática que se aplica hoy (del producto o de su categoría)
    @SerializedName("active_offer_percent") val activeOfferPercent: Double? = null,
    @SerializedName("active_offer_ends_at") val activeOfferEndsAt: String? = null,
    // oferta configurada en el propio producto (editor del admin)
    @SerializedName("offer_percent") val offerPercent: Double? = null,
    @SerializedName("offer_start_at") val offerStartAt: String? = null,
    @SerializedName("offer_end_at") val offerEndAt: String? = null

): Serializable {
    // El resultado viaja como argumento de una ruta de navegación: se codifica completo para que un
    // "/", "?" o "#" en cualquier campo no rompa la ruta. Navigation lo decodifica al leerlo.
    fun toJson(): String = URLEncoder
        .encode(Gson().toJson(this), StandardCharsets.UTF_8.toString())
        .replace("+", "%20") // Navigation no convierte "+" en espacio

    val isComingSoon: Boolean get() = phase == "PROXIMAMENTE"
    val isPresale: Boolean get() = phase == "PREVENTA"

    // lo que paga el cliente hoy (con IVA; precio de preventa si aplica)
    val salePrice: Double get() = effectivePrice ?: priceWithTax ?: price

    // precio normal con IVA (sin preventa ni oferta): el "antes" tachado
    val listPrice: Double get() = priceWithTax ?: price

    // hay rebaja visible (oferta o preventa más barata): se muestra el precio normal tachado
    val hasDiscount: Boolean get() = salePrice + 0.5 < listPrice

    // "-20 %" para la insignia; solo con oferta automática vigente
    val offerBadge: String?
        get() = activeOfferPercent?.takeIf { it > 0 && hasDiscount }?.let {
            "-" + (if (it % 1.0 == 0.0) it.toInt().toString() else it.toString()) + " %"
        }

    val isSoldOut: Boolean
        get() = when {
            isPresale -> presaleLeft != null && presaleLeft <= 0
            else -> stockStatus == "AGOTADO" || (available != null && available <= 0)
        }
    val isLowStock: Boolean get() = stockStatus == "ULTIMAS_UNIDADES"

    // tope para el selector de cantidad
    val maxQuantity: Int get() = (if (isPresale) presaleLeft else available) ?: 99

    companion object {
        fun fromJson(data: String): Product = Gson().fromJson(data, Product::class.java)
    }
}
