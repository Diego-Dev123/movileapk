package com.dogo.klotinecommercemvvm.data.repository

import com.dogo.klotinecommercemvvm.data.dataSource.remote.service.MercadoPagoCheckoutService
import com.dogo.klotinecommercemvvm.domain.model.CheckoutRequest
import com.dogo.klotinecommercemvvm.domain.model.CheckoutResponse
import com.dogo.klotinecommercemvvm.domain.model.Order
import com.dogo.klotinecommercemvvm.domain.repository.MercadoPagoCheckoutRepository
import com.dogo.klotinecommercemvvm.domain.util.Resource
import com.dogo.klotinecommercemvvm.domain.util.ResponseToRequest

class MercadoPagoCheckoutRepositoryImpl(
    private val service: MercadoPagoCheckoutService): MercadoPagoCheckoutRepository
{
    //conserva el motivo real del fallo (red caída, 401, producto eliminado...)
    override suspend fun createCheckoutPreference(checkoutRequest: CheckoutRequest): Resource<CheckoutResponse> =
        ResponseToRequest.send { service.createCheckoutPreference(checkoutRequest) }

    override suspend fun syncPayment(idOrder: Long): Resource<Order> =
        ResponseToRequest.send { service.syncPayment(idOrder) }
}
