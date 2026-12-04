package com.dogo.klotinecommercemvvm.geo

import com.dogo.klotinecommercemvvm.data.dataSource.remote.dto.GeoPlaceDto
import com.dogo.klotinecommercemvvm.domain.model.GeoPrecision
import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class GeoPlaceDtoTest {

    private val gson = Gson()

    // respuesta real de /geo/reverse para un punto de Pupiales (Nariño)
    private val reverseJson = """
        {"label":"Carrera 4 # 5-72","detail":"Pupiales, Nariño","address":"Carrera 4 # 5-72","name":null,
         "street":"Carrera 4","house_number":"5-72","neighborhood":null,"municipality":"Pupiales",
         "locality_names":["Pupiales"],"department":"Nariño","country_code":"co",
         "latitude":0.871117,"longitude":-77.640316,"precision":"building","confidence":1.0,"distance_m":2.59}
    """.trimIndent()

    @Test
    fun mapsBackendResponseToDomain() {
        val place = gson.fromJson(reverseJson, GeoPlaceDto::class.java).toDomain()!!
        assertEquals("Carrera 4 # 5-72", place.address)
        assertEquals("5-72", place.houseNumber)
        assertEquals("Pupiales", place.municipality)
        assertEquals("Nariño", place.department)
        assertEquals(GeoPrecision.BUILDING, place.precision)
        assertEquals(0.871117, place.point.latitude, 1e-9)
        assertNull(place.name)
    }

    @Test
    fun rejectsIncompleteOrForeignResults() {
        assertNull(gson.fromJson("""{"label":"Calle 5","latitude":3.4}""", GeoPlaceDto::class.java).toDomain())
        assertNull(
            gson.fromJson(
                """{"label":"Calle 5","latitude":0.1,"longitude":-78.4,"country_code":"ec"}""",
                GeoPlaceDto::class.java
            ).toDomain()
        )
    }

    @Test
    fun unknownPrecisionIsTreatedAsArea() {
        val place = gson.fromJson(
            """{"label":"Yumbo","detail":"Valle del Cauca","latitude":3.58,"longitude":-76.49,"precision":"city"}""",
            GeoPlaceDto::class.java
        ).toDomain()!!
        assertEquals(GeoPrecision.AREA, place.precision)
    }
}
