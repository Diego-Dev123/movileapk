package com.dogo.klotinecommercemvvm.presentation.screens.client.address.form

import com.dogo.klotinecommercemvvm.domain.model.Department
import com.dogo.klotinecommercemvvm.domain.model.GeoPlace
import com.dogo.klotinecommercemvvm.domain.model.GeoPoint
import com.dogo.klotinecommercemvvm.domain.model.Municipality

data class ClientAddressFormState(
    val id: String? = null,                    // null al crear; id de la dirección al editar
    val idUser: String? = null,
    val departments: List<Department> = emptyList(),
    val department: Department? = null,
    val municipality: Municipality? = null,
    val address: String = "",
    val addressSource: AddressSource = AddressSource.NONE,
    val neighborhood: String = "",             // no se muestra: llega del geocodificador o se conserva el de la dirección editada
    val location: GeoPoint? = null,            // punto confirmado del marcador; null mientras no se ajuste
    val locationApproximate: Boolean = false,  // punto de una vía, del GPS aproximado o del centro del municipio
    val nearby: GeoPlace? = null,              // dirección del punto del marcador (geocodificación inversa)
    val suggestions: List<GeoPlace> = emptyList(),
    val isSearching: Boolean = false,
    val isLocating: Boolean = false,
    val isResolvingPoint: Boolean = false,
    val needsZoom: Boolean = false,            // el usuario movió el mapa demasiado lejos para fijar una casa
    val geoUnavailable: Boolean = false,       // cuota agotada o servicio caído: modo manual
    val mapUnavailable: Boolean = false,       // el mapa base no cargó
    val errors: AddressFormErrors = AddressFormErrors()
) {
    // sin mapa o sin servicio de direcciones se permite guardar con la ubicación del municipio
    val manualMode: Boolean get() = geoUnavailable || mapUnavailable
}

// de dónde salió el texto del campo de dirección: decide si una geocodificación inversa puede reemplazarlo
enum class AddressSource {
    NONE,        // vacío
    TYPED,       // escrito por el usuario: nunca se reemplaza automáticamente
    SUGGESTION,  // sugerencia elegida
    REVERSE,     // llenado por la geocodificación inversa: se actualiza al mover el marcador
    SAVED        // dirección que se está editando
}

data class AddressFormErrors(
    val department: String? = null,
    val municipality: String? = null,
    val address: String? = null,
    val location: String? = null
) {
    val hasErrors: Boolean
        get() = department != null || municipality != null || address != null || location != null
}

// posición a la que debe ir la cámara del mapa
data class MapTarget(
    val point: GeoPoint,
    val zoom: Double
)
