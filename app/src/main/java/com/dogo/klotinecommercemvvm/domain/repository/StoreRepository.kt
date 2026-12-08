package com.dogo.klotinecommercemvvm.domain.repository

import com.dogo.klotinecommercemvvm.domain.model.AdjustStockRequest
import com.dogo.klotinecommercemvvm.domain.model.Coupon
import com.dogo.klotinecommercemvvm.domain.model.InventoryItem
import com.dogo.klotinecommercemvvm.domain.model.InventoryMovement
import com.dogo.klotinecommercemvvm.domain.model.Quote
import com.dogo.klotinecommercemvvm.domain.model.QuoteRequest
import com.dogo.klotinecommercemvvm.domain.model.StoreSettings
import com.dogo.klotinecommercemvvm.domain.util.Resource

interface StoreRepository {
    suspend fun quote(request: QuoteRequest): Resource<Quote>
    suspend fun inventory(onlyLow: Boolean): Resource<List<InventoryItem>>
    suspend fun movements(productId: Long): Resource<List<InventoryMovement>>
    suspend fun adjust(productId: Long, request: AdjustStockRequest): Resource<InventoryItem>
    suspend fun coupons(): Resource<List<Coupon>>
    suspend fun saveCoupon(coupon: Coupon): Resource<Coupon>
    suspend fun deleteCoupon(id: Long): Resource<Boolean>
    suspend fun settings(): Resource<StoreSettings>
    suspend fun updateSettings(settings: StoreSettings): Resource<StoreSettings>
}
