package com.dogo.klotinecommercemvvm.data.dataSource.remote

import com.dogo.klotinecommercemvvm.data.dataSource.remote.dto.GeoPlaceDto
import com.dogo.klotinecommercemvvm.data.dataSource.remote.service.GeoService
import com.dogo.klotinecommercemvvm.domain.model.GeoPoint
import com.dogo.klotinecommercemvvm.domain.model.SearchArea
import retrofit2.Response

class GeoRemoteDataSourceImpl(private val geoService: GeoService) : GeoRemoteDataSource {

    override suspend fun autocomplete(text: String, area: SearchArea): Response<List<GeoPlaceDto>> =
        geoService.autocomplete(text, area.near?.latitude, area.near?.longitude, area.municipality, area.department)

    override suspend fun search(text: String, area: SearchArea, cityOnly: Boolean): Response<List<GeoPlaceDto>> =
        geoService.search(
            text = text,
            type = if (cityOnly) "city" else null,
            lat = area.near?.latitude,
            lon = area.near?.longitude,
            municipality = area.municipality,
            department = area.department
        )

    override suspend fun reverse(point: GeoPoint): Response<GeoPlaceDto> =
        geoService.reverse(point.latitude, point.longitude)
}
