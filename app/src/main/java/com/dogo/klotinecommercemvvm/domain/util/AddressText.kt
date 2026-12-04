package com.dogo.klotinecommercemvvm.domain.util

/**
 * Reglas sobre el texto de una dirección colombiana ("Carrera 27 # 18-30"). Sirven para no reemplazar lo que
 * el usuario escribió con un resultado menos preciso del geocodificador (por ejemplo, solo "Carrera 27").
 */
object AddressText {

    // "# 18-30", "No. 18 30", "N° 18-30" o "18-30" al final de la vía
    private val HOUSE_NUMBER = Regex(
        "(#|\\bn[°º]|\\bno\\.?)\\s*\\d|\\d+\\s*[a-zA-Z]{0,3}\\s*-\\s*\\d+",
        RegexOption.IGNORE_CASE
    )
    private val DIGITS = Regex("\\d+")

    // ¿el texto incluye la placa (cruce y metros)?
    fun hasHouseNumber(text: String?): Boolean = text != null && HOUSE_NUMBER.containsMatchIn(text)

    /**
     * Texto que debe quedar en el campo al elegir una sugerencia.
     * - Si la sugerencia trae placa completa, se usa la sugerencia.
     * - Si el usuario ya escribió una placa y la sugerencia no la tiene (o tiene menos detalle), se conserva lo escrito.
     */
    fun afterSuggestion(typed: String, suggestionAddress: String?, suggestionHouseNumber: String?): String {
        val suggestion = suggestionAddress?.takeIf { it.isNotBlank() } ?: return typed
        if (!hasHouseNumber(typed)) return suggestion
        if (suggestionHouseNumber.isNullOrBlank()) return typed
        return if (isMoreDetailed(typed, suggestion)) typed else suggestion
    }

    /**
     * ¿Conviene reemplazar automáticamente la dirección actual con la de la geocodificación inversa?
     * Solo si el campo está vacío o lo llenó antes la misma geocodificación inversa (nunca lo escrito a mano).
     */
    fun canAutofill(current: String, filledAutomatically: Boolean): Boolean =
        current.isBlank() || filledAutomatically

    // compara la cantidad de números: "Calle 6 # 5-80" (6, 5, 80) es más detallado que "Calle 6 # 5" (6, 5)
    private fun isMoreDetailed(a: String, b: String): Boolean =
        DIGITS.findAll(a).count() > DIGITS.findAll(b).count()
}
