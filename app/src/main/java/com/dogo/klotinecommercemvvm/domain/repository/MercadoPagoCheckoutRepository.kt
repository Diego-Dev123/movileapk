package com.dogo.klotinecommercemvvm.domain.repository

import com.dogo.klotinecommercemvvm.domain.model.CheckoutRequest
import com.dogo.klotinecommercemvvm.domain.model.CheckoutResponse
import com.dogo.klotinecommercemvvm.domain.model.Order
import com.dogo.klotinecommercemvvm.domain.util.Resource

interface MercadoPagoCheckoutRepository {
    suspend fun createCheckoutPreference(checkoutRequest: CheckoutRequest): Resource<CheckoutResponse>
    suspend fun syncPayment(idOrder: Long): Resource<Order>
}
