package com.dogo.klotinecommercemvvm.data.dataSource.local

import com.dogo.klotinecommercemvvm.data.dataSource.local.dao.ShoppingBagDao
import com.dogo.klotinecommercemvvm.data.dataSource.local.entity.ShoppingBagEntity
import kotlinx.coroutines.flow.Flow

class ShoppingBagLocalDataSourceImpl(private val shoppingBagDao: ShoppingBagDao): ShoppingBagLocalDataSource {
    override suspend fun insert(product: ShoppingBagEntity) = shoppingBagDao.insert(product)

    override suspend fun insertAll(products: List<ShoppingBagEntity>) = shoppingBagDao.insertAll(products)

    override suspend fun findAll(): Flow<List<ShoppingBagEntity>> = shoppingBagDao.findAll()

    override suspend fun findById(id: String): ShoppingBagEntity? = shoppingBagDao.findById(id)

    override suspend fun update(id: String, quantity: Int) = shoppingBagDao.update(id, quantity)

    override suspend fun delete(id: String) = shoppingBagDao.delete(id)

    override suspend fun deleteAll() = shoppingBagDao.deleteAll()
}