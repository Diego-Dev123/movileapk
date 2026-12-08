package com.dogo.klotinecommercemvvm.domain.useCase.store

import com.dogo.klotinecommercemvvm.domain.model.AdjustStockRequest
import com.dogo.klotinecommercemvvm.domain.model.Coupon
import com.dogo.klotinecommercemvvm.domain.model.QuoteRequest
import com.dogo.klotinecommercemvvm.domain.model.StoreSettings
import com.dogo.klotinecommercemvvm.domain.repository.StoreRepository

// casos de uso de tienda: cotización (cliente), inventario, cupones e IVA (admin)
class StoreUseCases(private val repository: StoreRepository) {
    suspend fun quote(request: QuoteRequest) = repository.quote(request)
    suspend fun inventory(onlyLow: Boolean = false) = repository.inventory(onlyLow)
    suspend fun movements(productId: Long) = repository.movements(productId)
    suspend fun adjust(productId: Long, request: AdjustStockRequest) = repository.adjust(productId, request)
    suspend fun coupons() = repository.coupons()
    suspend fun saveCoupon(coupon: Coupon) = repository.saveCoupon(coupon)
    suspend fun deleteCoupon(id: Long) = repository.deleteCoupon(id)
    suspend fun settings() = repository.settings()
    suspend fun updateSettings(settings: StoreSettings) = repository.updateSettings(settings)
}
