package com.dogo.klotinecommercemvvm.domain.repository

import com.dogo.klotinecommercemvvm.domain.model.Address
import com.dogo.klotinecommercemvvm.domain.util.Resource
import kotlinx.coroutines.flow.Flow

interface AddressRepository {

    suspend fun create(address: Address): Resource<Address>
    suspend fun update(id: String, address: Address): Resource<Address>
    suspend fun delete(id: String): Resource<Boolean>
    // lista del backend (BD); se actualiza sola al crear, editar o borrar
    suspend fun findByUser(idUser: String): Flow<Resource<List<Address>>>
}