package com.dogo.klotinecommercemvvm.domain.repository

import com.dogo.klotinecommercemvvm.domain.model.ShoppingBagProduct
import kotlinx.coroutines.flow.Flow

interface ShoppingBagRepository {

    suspend fun add (product: ShoppingBagProduct)
    suspend fun delete (id: String)
    fun findAll(): Flow<List<ShoppingBagProduct>>

    suspend fun findById(id: String): ShoppingBagProduct?
}