package com.dogo.klotinecommercemvvm.data.dataSource.remote.service

import com.dogo.klotinecommercemvvm.domain.model.CheckoutRequest
import com.dogo.klotinecommercemvvm.domain.model.CheckoutResponse
import com.dogo.klotinecommercemvvm.domain.model.Order
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Path

interface MercadoPagoCheckoutService {

    // crea el pedido con la dirección y el carrito y devuelve el enlace de pago
    @POST("payment/checkout")
    suspend fun createCheckoutPreference(@Body request: CheckoutRequest): Response<CheckoutResponse>

    // revisa en Mercado Pago el pago del pedido (al volver del checkout)
    @POST("payment/orders/{id}/sync")
    suspend fun syncPayment(@Path("id") idOrder: Long): Response<Order>
}
