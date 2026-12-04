package com.dogo.klotinecommercemvvm.data.dataSource.remote.service

import com.dogo.klotinecommercemvvm.domain.model.Address
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface AddressService {
    @POST("address")
    suspend fun create(@Body address: Address): Response<Address>
    @PUT("address/{id}")
    suspend fun update(@Path("id") id: String, @Body address: Address): Response<Address>
    @DELETE("address/{id}")
    suspend fun delete(@Path("id") id: String): Response<Boolean>
    @GET("address/user/{id_user}")
    suspend fun findByUser(@Path("id_user") idUser: String): Response<List<Address>>
}