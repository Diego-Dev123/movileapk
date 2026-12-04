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
    @SerializedName("imageToUpdate[]")val imageToUpdate: List<Int>? = listOf()

): Serializable {
    // El resultado viaja como argumento de una ruta de navegación: se codifica completo para que un
    // "/", "?" o "#" en cualquier campo no rompa la ruta. Navigation lo decodifica al leerlo.
    fun toJson(): String = URLEncoder
        .encode(Gson().toJson(this), StandardCharsets.UTF_8.toString())
        .replace("+", "%20") // Navigation no convierte "+" en espacio

    companion object {
        fun fromJson(data: String): Product = Gson().fromJson(data, Product::class.java)
    }
}
