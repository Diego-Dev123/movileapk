package com.dogo.klotinecommercemvvm.domain.model

import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import java.io.Serializable
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

data class ShoppingBagProduct(
    @SerializedName("id") val id: String,
    @SerializedName("name")val name: String,
    @SerializedName("price")val price: Double,
    @SerializedName("image1")val image1: String,
    @SerializedName("id_category")val idCategory: String,
    @SerializedName("quantity")var quantity: Int,
    // stock que queda (lo manda el backend al leer el carrito); null = sin control
    @SerializedName("available") val available: Int? = null,

): Serializable {
    fun toJson(): String = Gson().toJson(
        ShoppingBagProduct(
            id,
            name,
            price,
            if (!image1.isNullOrBlank()) {
                URLEncoder.encode(image1, StandardCharsets.UTF_8.toString())
            } else {
                ""
            },
            idCategory,
            quantity
        )
    )

    companion object {
        fun fromJson(data: String): ShoppingBagProduct = Gson().fromJson(data, ShoppingBagProduct::class.java)
    }
}
