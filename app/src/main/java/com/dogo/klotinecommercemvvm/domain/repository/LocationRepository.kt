package com.dogo.klotinecommercemvvm.domain.repository

import com.dogo.klotinecommercemvvm.domain.model.Department
import com.dogo.klotinecommercemvvm.domain.model.DeviceLocation
import com.dogo.klotinecommercemvvm.domain.model.GeoPlace
import com.dogo.klotinecommercemvvm.domain.model.GeoPoint
import com.dogo.klotinecommercemvvm.domain.model.SearchArea
import com.dogo.klotinecommercemvvm.domain.util.Resource

interface LocationRepository {

    suspend fun getDepartments(): Resource<List<Department>>

    // sugerencias mientras se escribe
    suspend fun searchAddress(query: String, area: SearchArea): Resource<List<GeoPlace>>

    // dirección escrita a mano -> lugar más probable (o null si no hay resultados)
    suspend fun geocodeAddress(query: String, area: SearchArea): Resource<GeoPlace?>

    // centro urbano de un municipio
    suspend fun geocodeMunicipality(municipality: String, department: String, near: GeoPoint?): Resource<GeoPlace?>

    // punto del mapa -> dirección aproximada (o null si no hay nada cerca)
    suspend fun reverseGeocode(point: GeoPoint): Resource<GeoPlace?>

    suspend fun getCurrentLocation(): Resource<DeviceLocation>
}
