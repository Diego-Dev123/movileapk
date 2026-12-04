package com.dogo.klotinecommercemvvm.domain.model

data class GeoPoint(
    val latitude: Double,
    val longitude: Double
)

// qué tan exacto es un resultado de geocodificación
enum class GeoPrecision {
    BUILDING,   // con placa: "Carrera 25 # 15-26"
    STREET,     // solo la vía: "Carrera 25"
    AREA        // barrio, municipio o similar
}

/**
 * Lugar devuelto por el servicio de direcciones del backend (autocompletado, búsqueda o geocodificación inversa).
 * No depende del proveedor de mapas que use el servidor.
 */
data class GeoPlace(
    val label: String,                 // texto principal de la sugerencia
    val detail: String?,               // texto secundario: barrio, municipio, departamento
    val address: String?,              // dirección con nomenclatura colombiana; null si no hay vía
    val name: String?,                 // nombre del establecimiento o punto de interés
    val houseNumber: String?,          // placa normalizada, p. ej. "15-26"
    val neighborhood: String?,
    val municipality: String?,
    val localityNames: List<String>,   // nombres candidatos para reconocer el municipio en DIVIPOLA
    val department: String?,
    val point: GeoPoint,
    val precision: GeoPrecision
)

// zona que prioriza las búsquedas: el municipio elegido y un punto cercano
data class SearchArea(
    val near: GeoPoint?,
    val municipality: String?,
    val department: String?
)

// posición del dispositivo; aproximada cuando solo hay permiso de ubicación aproximada o la precisión es baja
data class DeviceLocation(
    val point: GeoPoint,
    val accuracyMeters: Float?,
    val isApproximate: Boolean
)
