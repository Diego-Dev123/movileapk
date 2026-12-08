package com.dogo.klotinecommercemvvm.data.dataSource.remote.service

import com.dogo.klotinecommercemvvm.domain.model.Order
import com.dogo.klotinecommercemvvm.domain.model.UpdateOrderStatusRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface OrdersService {

    // solo admin; status opcional, varios separados por coma
    @GET("orders")
    suspend fun findAll(@Query("status") status: String? = null): Response<List<Order>>

    @GET("orders/user/{id_user}")
    suspend fun findByUser(@Path("id_user") idUser: String): Response<List<Order>>

    @GET("orders/{id}")
    suspend fun findById(@Path("id") id: Long): Response<Order>

    @PUT("orders/{id}/status")
    suspend fun updateStatus(@Path("id") id: Long, @Body request: UpdateOrderStatusRequest): Response<Order>
}
