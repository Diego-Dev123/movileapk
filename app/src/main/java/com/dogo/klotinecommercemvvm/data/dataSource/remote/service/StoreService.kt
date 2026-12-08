package com.dogo.klotinecommercemvvm.data.dataSource.remote.service

import com.dogo.klotinecommercemvvm.domain.model.AdjustStockRequest
import com.dogo.klotinecommercemvvm.domain.model.Coupon
import com.dogo.klotinecommercemvvm.domain.model.InventoryItem
import com.dogo.klotinecommercemvvm.domain.model.InventoryMovement
import com.dogo.klotinecommercemvvm.domain.model.Quote
import com.dogo.klotinecommercemvvm.domain.model.QuoteRequest
import com.dogo.klotinecommercemvvm.domain.model.StoreSettings
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

// inventario, cupones y ajustes de tienda (admin) + cotización del carrito (cliente)
interface StoreService {

    @POST("orders/quote")
    suspend fun quote(@Body request: QuoteRequest): Response<Quote>

    @GET("inventory")
    suspend fun inventory(@Query("low") low: Boolean): Response<List<InventoryItem>>

    @GET("inventory/{id}/movements")
    suspend fun movements(@Path("id") productId: Long): Response<List<InventoryMovement>>

    @PUT("inventory/{id}")
    suspend fun adjust(@Path("id") productId: Long, @Body request: AdjustStockRequest): Response<InventoryItem>

    @GET("coupons")
    suspend fun coupons(): Response<List<Coupon>>

    @POST("coupons")
    suspend fun createCoupon(@Body coupon: Coupon): Response<Coupon>

    @PUT("coupons/{id}")
    suspend fun updateCoupon(@Path("id") id: Long, @Body coupon: Coupon): Response<Coupon>

    @DELETE("coupons/{id}")
    suspend fun deleteCoupon(@Path("id") id: Long): Response<Boolean>

    @GET("settings/store")
    suspend fun settings(): Response<StoreSettings>

    @PUT("settings/store")
    suspend fun updateSettings(@Body settings: StoreSettings): Response<StoreSettings>
}
