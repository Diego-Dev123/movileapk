package com.dogo.klotinecommercemvvm.data.dataSource.remote

import com.dogo.klotinecommercemvvm.data.dataSource.remote.dto.GeoPlaceDto
import com.dogo.klotinecommercemvvm.domain.model.GeoPoint
import com.dogo.klotinecommercemvvm.domain.model.SearchArea
import retrofit2.Response

interface GeoRemoteDataSource {

    suspend fun autocomplete(text: String, area: SearchArea): Response<List<GeoPlaceDto>>

    suspend fun search(text: String, area: SearchArea, cityOnly: Boolean = false): Response<List<GeoPlaceDto>>

    suspend fun reverse(point: GeoPoint): Response<GeoPlaceDto>
}
