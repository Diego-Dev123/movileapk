package com.dogo.klotinecommercemvvm.data.repository

import com.dogo.klotinecommercemvvm.data.dataSource.local.ShoppingBagLocalDataSource
import com.dogo.klotinecommercemvvm.data.mapper.toEntity
import com.dogo.klotinecommercemvvm.data.mapper.toShoppingBagProduct
import com.dogo.klotinecommercemvvm.domain.model.ShoppingBagProduct
import com.dogo.klotinecommercemvvm.domain.repository.ShoppingBagRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.runBlocking

class ShoppingBagRepositoryImpl(private val localDataSource: ShoppingBagLocalDataSource): ShoppingBagRepository {
    override suspend fun add(product: ShoppingBagProduct) {
        if (localDataSource.findById(product.id) == null) {
            localDataSource.insert(product.toEntity())
        } else {
            localDataSource.update(product.id, product.quantity)
        }
    }

    override suspend fun delete(id: String) {
        localDataSource.delete(id)
    }

    override fun findAll(): Flow<List<ShoppingBagProduct>> = flow {
        localDataSource.findAll().collect() { data ->
            emit(data.map { shoppingBagEntity -> shoppingBagEntity.toShoppingBagProduct() })
        }
    }

    override suspend fun findById(id: String): ShoppingBagProduct? {

        val data = runBlocking(context = Dispatchers.IO) {
            localDataSource.findById(id)
        }
        if (data != null) {
            return data.toShoppingBagProduct()
        }
        return null
    }
}