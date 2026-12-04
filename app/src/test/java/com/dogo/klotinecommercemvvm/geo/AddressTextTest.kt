package com.dogo.klotinecommercemvvm.geo

import com.dogo.klotinecommercemvvm.domain.util.AddressText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AddressTextTest {

    @Test
    fun recognizesColombianHouseNumbers() {
        assertTrue(AddressText.hasHouseNumber("Carrera 27 # 18-30"))
        assertTrue(AddressText.hasHouseNumber("Calle 18A No. 20 128"))
        assertTrue(AddressText.hasHouseNumber("Transversal 3 N° 18-17"))
        assertTrue(AddressText.hasHouseNumber("Cra 4 6-20"))
        assertFalse(AddressText.hasHouseNumber("Carrera 27"))
        assertFalse(AddressText.hasHouseNumber("Unicentro Pasto"))
        assertFalse(AddressText.hasHouseNumber(null))
    }

    @Test
    fun keepsTypedAddressWhenSuggestionIsLessPrecise() {
        // la sugerencia es solo la vía: no se pierde la placa escrita
        assertEquals("Carrera 4 # 5-72", AddressText.afterSuggestion("Carrera 4 # 5-72", "Carrera 4", null))
        // la sugerencia tiene menos números que lo escrito
        assertEquals("Calle 6 # 5-80", AddressText.afterSuggestion("Calle 6 # 5-80", "Calle 6 # 5", "5"))
    }

    @Test
    fun usesSuggestionWhenItIsAtLeastAsPrecise() {
        assertEquals("Carrera 27 # 18-30", AddressText.afterSuggestion("carrera 27 18 30", "Carrera 27 # 18-30", "18-30"))
        assertEquals("Calle 18", AddressText.afterSuggestion("Calle 18", "Calle 18", null))
        assertEquals("Hotel Jhon Marc", AddressText.afterSuggestion("hotel jh", "Hotel Jhon Marc", null))
        assertEquals("texto", AddressText.afterSuggestion("texto", null, null))
    }

    @Test
    fun reverseGeocodingNeverOverwritesManualText() {
        assertTrue(AddressText.canAutofill("", filledAutomatically = false))
        assertTrue(AddressText.canAutofill("Carrera 25 # 15-26", filledAutomatically = true))
        assertFalse(AddressText.canAutofill("Carrera 25 # 15-30 apto 201", filledAutomatically = false))
    }
}
