package com.dogo.klotinecommercemvvm.data.dataSource.remote

import com.dogo.klotinecommercemvvm.domain.model.Address
import retrofit2.Response

interface AddressRemoteDataSource {

    suspend fun create(address: Address): Response<Address>
    suspend fun update(id: String, address: Address): Response<Address>
    suspend fun delete(id: String): Response<Boolean>
    suspend fun findByUser(idUser: String): Response<List<Address>>
}
