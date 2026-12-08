package com.dogo.klotinecommercemvvm.domain.model

import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import java.io.Serializable
import java.net.URLEncoder
import java.nio.charset.StandardCharsets


data class Category(
    @SerializedName("id") val id: String? = null,
    @SerializedName("name") val name: String,
    @SerializedName("description") val description: String,
    @SerializedName("image") val image: String? = null,
    // oferta automática para todos los productos de la categoría
    @SerializedName("offer_percent") val offerPercent: Double? = null,
    @SerializedName("offer_start_at") val offerStartAt: String? = null,
    @SerializedName("offer_end_at") val offerEndAt: String? = null,

    ): Serializable {
    fun toJson(): String = Gson().toJson(copy(
        image = if (!image.isNullOrBlank()) {
            URLEncoder.encode(image, StandardCharsets.UTF_8.toString())
        } else {
            ""
        }
    ))

    companion object {
        fun fromJson(data: String): Category = Gson().fromJson(data, Category::class.java)
    }
}
