package com.dogo.klotinecommercemvvm.presentation.screens.client.address.form

import com.dogo.klotinecommercemvvm.domain.util.GeoUtils

object AddressFormValidator {

    const val ADDRESS_MIN_LENGTH = 5
    const val ADDRESS_MAX_LENGTH = 150 // la columna admite 255; 150 alcanza para cualquier dirección colombiana

    // letras (con tildes y ñ), números, espacios y los signos de una dirección: # - . , ° º / ( ) + & '
    // el + permite códigos de ubicación que algunos usuarios escriben en zonas rurales (p. ej. "8FVC9G8F+6X")
    private val ALLOWED = Regex("^[\\p{L}\\p{M}\\p{N} #\\-.,°º/()+&']+$")
    private val CONTROL_CHARS = Regex("[\\p{Cntrl}\\p{Cf}]")
    private val SPACES = Regex("\\s+")

    // limpieza mientras se escribe: sin saltos de línea ni caracteres invisibles, y con tope de longitud
    fun sanitizeInput(value: String): String =
        value.replace(CONTROL_CHARS, " ").take(ADDRESS_MAX_LENGTH)

    // versión que se guarda: sin espacios repetidos ni en los extremos
    fun normalize(value: String): String = value.replace(SPACES, " ").trim()

    fun validate(state: ClientAddressFormState): AddressFormErrors {
        val address = normalize(state.address)
        val location = state.location

        return AddressFormErrors(
            department = if (state.department == null) "Selecciona el departamento" else null,
            municipality = when {
                state.municipality == null -> "Selecciona el municipio"
                state.department?.municipalities?.none { it.code == state.municipality.code } == true ->
                    "El municipio no pertenece al departamento"
                else -> null
            },
            address = when {
                address.isEmpty() -> "Ingresa la dirección"
                address.length < ADDRESS_MIN_LENGTH -> "La dirección es muy corta"
                address.length > ADDRESS_MAX_LENGTH -> "Máximo $ADDRESS_MAX_LENGTH caracteres"
                !ALLOWED.matches(address) -> "Usa solo letras, números y los signos # - . , /"
                else -> null
            },
            location = when {
                location == null -> "Ajusta el marcador en el mapa para confirmar la ubicación"
                !GeoUtils.isInsideColombia(location) -> "La ubicación debe estar en Colombia"
                else -> null
            }
        )
    }
}
