package com.dogo.klotinecommercemvvm.geo

import com.dogo.klotinecommercemvvm.domain.model.Department
import com.dogo.klotinecommercemvvm.domain.model.GeoPoint
import com.dogo.klotinecommercemvvm.domain.model.Municipality
import com.dogo.klotinecommercemvvm.domain.util.GeoUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GeoUtilsTest {

    // coordenadas reales de assets/divipola.json
    private val narino = Department(
        "52", "Nariño", listOf(
            Municipality("52001", "Pasto", 1.212352, -77.278795),
            Municipality("52022", "Aldana", 0.882381, -77.700564),
            Municipality("52356", "Ipiales", 0.827732, -77.646367),
            Municipality("52560", "Potosí", 0.806639, -77.573003),
            Municipality("52585", "Pupiales", 0.870442, -77.636042)
        )
    )
    private val valle = Department(
        "76", "Valle del Cauca", listOf(
            Municipality("76001", "Santiago de Cali", 3.413686, -76.52133),
            Municipality("76892", "Yumbo", 3.540097, -76.499893)
        )
    )
    private val bogota = Department("11", "Bogotá, D.C.", listOf(Municipality("11001", "Bogotá, D.C.", 4.649251, -74.106992)))
    private val departments = listOf(narino, valle, bogota)

    @Test
    fun matchesByNameInsideTheDepartment() {
        val (dep, muni) = GeoUtils.matchDivipola(departments, "Nariño", listOf("Pupiales"), GeoPoint(0.8711, -77.6403))
        assertEquals("52", dep?.code)
        assertEquals("52585", muni?.code)
    }

    @Test
    fun acceptsShortNamesAndMissingAccents() {
        val (dep, muni) = GeoUtils.matchDivipola(departments, "Valle del Cauca", listOf("Cali"), GeoPoint(3.4372, -76.5225))
        assertEquals("76", dep?.code)
        assertEquals("76001", muni?.code)

        val (dep2, muni2) = GeoUtils.matchDivipola(departments, "Narino", listOf("Perímetro Urbano Pasto"), null)
        assertEquals("52", dep2?.code)
        assertEquals("52001", muni2?.code)
    }

    @Test
    fun bogotaIsFoundWithoutDepartment() {
        // el geocodificador entrega una región ("RAP (Especial) Central") en lugar del departamento
        val (dep, muni) = GeoUtils.matchDivipola(departments, null, listOf("Bogotá"), GeoPoint(4.6097, -74.0817))
        assertEquals("11", dep?.code)
        assertEquals("11001", muni?.code)
    }

    @Test
    fun fallsBackToTheNearestMunicipalitySeat() {
        // sin nombre de municipio, cerca de la cabecera de Yumbo
        val (dep, muni) = GeoUtils.matchDivipola(departments, "Valle del Cauca", emptyList(), GeoPoint(3.5823, -76.4950))
        assertEquals("76", dep?.code)
        assertEquals("76892", muni?.code)
    }

    @Test
    fun doesNotGuessFarAwayMunicipalities() {
        // punto en zona rural lejos de cualquier cabecera de la lista
        val (dep, muni) = GeoUtils.matchDivipola(departments, "Nariño", listOf("Vereda Desconocida"), GeoPoint(1.9, -78.5))
        assertEquals("52", dep?.code)
        assertNull(muni)
    }

    @Test
    fun colombiaBoundingBox() {
        assertTrue(GeoUtils.isInsideColombia(GeoPoint(1.2136, -77.2810)))
        assertFalse(GeoUtils.isInsideColombia(GeoPoint(40.4, -3.7)))
    }
}
