package com.dogo.klotinecommercemvvm.data.dataSource.local

import com.dogo.klotinecommercemvvm.data.dataSource.local.entity.AddressEntity
import kotlinx.coroutines.flow.Flow

interface AddressLocalDataSource {

    suspend fun create(address: AddressEntity)
    suspend fun insertAll(addresses: List<AddressEntity>)
    fun findByUser(idUser: String): Flow<List<AddressEntity>>
    suspend fun update(address: AddressEntity)
    suspend fun delete(id: String)
    suspend fun sync(upserts: List<AddressEntity>, deletedIds: List<String>)

}
