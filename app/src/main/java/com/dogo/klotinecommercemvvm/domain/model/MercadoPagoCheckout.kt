package com.dogo.klotinecommercemvvm.domain.model

import com.google.gson.annotations.SerializedName

// solo ids y cantidades: el backend pone los precios
data class CheckoutRequest(
    // null cuando se recoge en tienda
    @SerializedName("id_address") val idAddress: Long?,
    @SerializedName("products") val products: List<CheckoutProduct>,
    @SerializedName("coupon_code") val couponCode: String? = null,
    // ENVIO o RECOGIDA
    @SerializedName("delivery_method") val deliveryMethod: String = "ENVIO",
    @SerializedName("id_pickup_point") val idPickupPoint: Long? = null
)

data class CheckoutProduct(
    @SerializedName("id") val id: Long,
    @SerializedName("quantity") val quantity: Int
)

data class CheckoutResponse(
    @SerializedName("init_point") val init_point: String? = null,
    @SerializedName("id_order") val idOrder: Long? = null
)
