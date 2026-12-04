package com.dogo.klotinecommercemvvm.domain.model

import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import java.io.Serializable


data class Address(

    @SerializedName("id")val id: String? = null,
    @SerializedName("address")val address: String,
    // ya no se pide en el formulario, pero se conserva: se llena con el barrio que devuelve Google cuando lo hay
    // y las direcciones antiguas mantienen el que tenían
    @SerializedName("neighborhood")val neighborhood: String? = null,
    @SerializedName("id_user")val idUser: String? = null,

    // DIVIPOLA (códigos DANE) y coordenadas del marcador; nulos en direcciones creadas antes del mapa
    @SerializedName("department_code")val departmentCode: String? = null,
    @SerializedName("department")val department: String? = null,
    @SerializedName("municipality_code")val municipalityCode: String? = null,
    @SerializedName("municipality")val municipality: String? = null,
    @SerializedName("latitude")val latitude: Double? = null,
    @SerializedName("longitude")val longitude: Double? = null

): Serializable {

    fun toJson(): String = Gson().toJson(this)

    companion object {
        fun fromJson(data: String): Address = Gson().fromJson(data, Address::class.java)
    }
}
