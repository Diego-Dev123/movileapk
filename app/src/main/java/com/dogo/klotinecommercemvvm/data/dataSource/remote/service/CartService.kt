package com.dogo.klotinecommercemvvm.data.dataSource.remote.service

import com.dogo.klotinecommercemvvm.domain.model.ShoppingBagProduct
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Path

// carrito del usuario del token: vive en la BD del backend, no en el teléfono
interface CartService {

    @GET("cart")
    suspend fun mine(): Response<List<ShoppingBagProduct>>

    // cantidad 0 lo quita; responde el carrito completo
    @PUT("cart/{productId}")
    suspend fun setQuantity(@Path("productId") productId: String, @Body body: Map<String, Int>): Response<List<ShoppingBagProduct>>

    @DELETE("cart/{productId}")
    suspend fun remove(@Path("productId") productId: String): Response<List<ShoppingBagProduct>>

    @DELETE("cart")
    suspend fun clear(): Response<Boolean>
}
