package com.dogo.klotinecommercemvvm.domain.repository

import com.dogo.klotinecommercemvvm.domain.model.Address
import com.dogo.klotinecommercemvvm.domain.util.Resource
import kotlinx.coroutines.flow.Flow

interface AddressRepository {

    suspend fun create(address: Address): Resource<Address>
    suspend fun update(id: String, address: Address): Resource<Address>
    suspend fun delete(id: String): Resource<Boolean>
    // primero la copia de Room y luego lo que diga el servidor
    suspend fun findByUser(idUser: String): Flow<Resource<List<Address>>>
}