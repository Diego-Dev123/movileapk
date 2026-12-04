package com.dogo.klotinecommercemvvm.data.dataSource.remote.service

import com.dogo.klotinecommercemvvm.data.dataSource.remote.dto.GeoPlaceDto
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

// Direcciones y mapas a través del backend: la app nunca llama al proveedor ni conoce su clave.
interface GeoService {

    @GET("geo/autocomplete")
    suspend fun autocomplete(
        @Query("text") text: String,
        @Query("lat") lat: Double?,
        @Query("lon") lon: Double?,
        @Query("municipality") municipality: String?,
        @Query("department") department: String?
    ): Response<List<GeoPlaceDto>>

    @GET("geo/search")
    suspend fun search(
        @Query("text") text: String,
        @Query("type") type: String?,
        @Query("lat") lat: Double?,
        @Query("lon") lon: Double?,
        @Query("municipality") municipality: String?,
        @Query("department") department: String?
    ): Response<List<GeoPlaceDto>>

    @GET("geo/reverse")
    suspend fun reverse(
        @Query("lat") lat: Double,
        @Query("lon") lon: Double
    ): Response<GeoPlaceDto>
}
