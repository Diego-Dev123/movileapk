package com.dogo.klotinecommercemvvm.data.repository

import com.dogo.klotinecommercemvvm.data.dataSource.remote.service.StoreService
import com.dogo.klotinecommercemvvm.domain.model.AdjustStockRequest
import com.dogo.klotinecommercemvvm.domain.model.Coupon
import com.dogo.klotinecommercemvvm.domain.model.QuoteRequest
import com.dogo.klotinecommercemvvm.domain.model.StoreSettings
import com.dogo.klotinecommercemvvm.domain.repository.StoreRepository
import com.dogo.klotinecommercemvvm.domain.util.ResponseToRequest

// sin caché: stock, cupones e IVA siempre vienen del servidor
class StoreRepositoryImpl(private val service: StoreService) : StoreRepository {
    override suspend fun quote(request: QuoteRequest) = ResponseToRequest.send { service.quote(request) }
    override suspend fun inventory(onlyLow: Boolean) = ResponseToRequest.send { service.inventory(onlyLow) }
    override suspend fun movements(productId: Long) = ResponseToRequest.send { service.movements(productId) }
    override suspend fun adjust(productId: Long, request: AdjustStockRequest) =
        ResponseToRequest.send { service.adjust(productId, request) }
    override suspend fun coupons() = ResponseToRequest.send { service.coupons() }
    override suspend fun saveCoupon(coupon: Coupon) = ResponseToRequest.send {
        if (coupon.id == null) service.createCoupon(coupon) else service.updateCoupon(coupon.id, coupon)
    }
    override suspend fun deleteCoupon(id: Long) = ResponseToRequest.send { service.deleteCoupon(id) }
    override suspend fun settings() = ResponseToRequest.send { service.settings() }
    override suspend fun updateSettings(settings: StoreSettings) = ResponseToRequest.send { service.updateSettings(settings) }
}
