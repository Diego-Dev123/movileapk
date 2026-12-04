package com.dogo.klotinecommercemvvm.data.dataSource.local

import com.dogo.klotinecommercemvvm.data.dataSource.local.dao.AddressDao
import com.dogo.klotinecommercemvvm.data.dataSource.local.entity.AddressEntity
import kotlinx.coroutines.flow.Flow

class AddressLocalDataSourceImpl(private val addressDao: AddressDao) : AddressLocalDataSource {

    override suspend fun create(address: AddressEntity) = addressDao.insert(address)

    override suspend fun insertAll(addresses: List<AddressEntity>) = addressDao.insertAll(addresses)

    override fun findByUser(idUser: String): Flow<List<AddressEntity>> = addressDao.getByUser(idUser)

    // la fila completa se reemplaza: así se actualizan también DIVIPOLA y coordenadas
    override suspend fun update(address: AddressEntity) = addressDao.insert(address)

    override suspend fun delete(id: String) = addressDao.delete(id)

    override suspend fun sync(upserts: List<AddressEntity>, deletedIds: List<String>) =
        addressDao.sync(upserts, deletedIds)
}
