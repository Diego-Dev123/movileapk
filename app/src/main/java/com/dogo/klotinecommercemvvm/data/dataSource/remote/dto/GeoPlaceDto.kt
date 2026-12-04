package com.dogo.klotinecommercemvvm.data.dataSource.remote.dto

import com.dogo.klotinecommercemvvm.domain.model.GeoPlace
import com.dogo.klotinecommercemvvm.domain.model.GeoPoint
import com.dogo.klotinecommercemvvm.domain.model.GeoPrecision
import com.google.gson.annotations.SerializedName

// Formato de /geo/autocomplete, /geo/search y /geo/reverse del backend
data class GeoPlaceDto(
    @SerializedName("label") val label: String?,
    @SerializedName("detail") val detail: String?,
    @SerializedName("address") val address: String?,
    @SerializedName("name") val name: String?,
    @SerializedName("house_number") val houseNumber: String?,
    @SerializedName("neighborhood") val neighborhood: String?,
    @SerializedName("municipality") val municipality: String?,
    @SerializedName("locality_names") val localityNames: List<String>?,
    @SerializedName("department") val department: String?,
    @SerializedName("country_code") val countryCode: String?,
    @SerializedName("latitude") val latitude: Double?,
    @SerializedName("longitude") val longitude: Double?,
    @SerializedName("precision") val precision: String?
) {
    // descarta respuestas incompletas o de otro país
    fun toDomain(): GeoPlace? {
        val lat = latitude ?: return null
        val lng = longitude ?: return null
        val text = label?.takeIf { it.isNotBlank() } ?: return null
        if (countryCode != null && !countryCode.equals("co", ignoreCase = true)) return null
        return GeoPlace(
            label = text,
            detail = detail?.takeIf { it.isNotBlank() },
            address = address?.takeIf { it.isNotBlank() },
            name = name?.takeIf { it.isNotBlank() },
            houseNumber = houseNumber?.takeIf { it.isNotBlank() },
            neighborhood = neighborhood?.takeIf { it.isNotBlank() },
            municipality = municipality?.takeIf { it.isNotBlank() },
            localityNames = localityNames.orEmpty().filter { it.isNotBlank() },
            department = department?.takeIf { it.isNotBlank() },
            point = GeoPoint(lat, lng),
            precision = when (precision) {
                "building" -> GeoPrecision.BUILDING
                "street" -> GeoPrecision.STREET
                else -> GeoPrecision.AREA
            }
        )
    }
}
