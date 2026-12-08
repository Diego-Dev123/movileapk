package com.dogo.klotinecommercemvvm.data.dataSource.local


import com.dogo.klotinecommercemvvm.data.dataSource.local.entity.ShoppingBagEntity
import kotlinx.coroutines.flow.Flow

interface ShoppingBagLocalDataSource {

    suspend fun insert(product: ShoppingBagEntity)
    suspend fun insertAll(products: List<ShoppingBagEntity>)
    suspend fun findAll(): Flow<List<ShoppingBagEntity>>
    suspend fun findById(id: String): ShoppingBagEntity?
    suspend fun update(id: String, quantity: Int)
    suspend fun delete(id: String)
    suspend fun deleteAll()
}