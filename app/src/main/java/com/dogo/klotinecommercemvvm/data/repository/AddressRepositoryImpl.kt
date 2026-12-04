package com.dogo.klotinecommercemvvm.data.repository

import com.dogo.klotinecommercemvvm.data.dataSource.local.AddressLocalDataSource
import com.dogo.klotinecommercemvvm.data.dataSource.local.AuthLocalDataSource
import com.dogo.klotinecommercemvvm.data.dataSource.local.entity.AddressEntity
import com.dogo.klotinecommercemvvm.data.dataSource.remote.AddressRemoteDataSource
import com.dogo.klotinecommercemvvm.data.mapper.toAddress
import com.dogo.klotinecommercemvvm.data.mapper.toAddressEntity
import com.dogo.klotinecommercemvvm.domain.model.Address
import com.dogo.klotinecommercemvvm.domain.repository.AddressRepository
import com.dogo.klotinecommercemvvm.domain.util.Resource
import com.dogo.klotinecommercemvvm.domain.util.ResponseToRequest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class AddressRepositoryImpl(
    private val remoteDataSource: AddressRemoteDataSource,
    private val localDataSource: AddressLocalDataSource,
    private val authLocalDataSource: AuthLocalDataSource
) : AddressRepository {

    // el backend confirma y luego se guarda la copia local; el Flow de Room actualiza la lista solo
    override suspend fun create(address: Address): Resource<Address> {
        val result = ResponseToRequest.send { remoteDataSource.create(address) }
        if (result is Resource.Success) {
            localDataSource.create(result.data.toAddressEntity(ownerOf(result.data, address)))
        }
        return result
    }

    override suspend fun update(id: String, address: Address): Resource<Address> {
        val result = ResponseToRequest.send { remoteDataSource.update(id, address) }
        if (result is Resource.Success) {
            val saved = result.data
            localDataSource.update(saved.toAddressEntity(ownerOf(saved, address)))
            // si es la dirección de entrega de la sesión, la sesión guarda la versión editada
            if (selectedAddressId() == id) authLocalDataSource.updateAddress(saved.copy(id = saved.id ?: id))
        }
        return result
    }

    override suspend fun delete(id: String): Resource<Boolean> {
        val result = ResponseToRequest.send { remoteDataSource.delete(id) }
        if (result is Resource.Success) {
            localDataSource.delete(id)
            // una dirección eliminada no puede quedar como dirección de entrega
            if (selectedAddressId() == id) authLocalDataSource.updateAddress(null)
        }
        return result
    }

    //Room primero (respuesta inmediata, también sin conexión) y una sola consulta al servidor que actualiza Room
    override suspend fun findByUser(idUser: String): Flow<Resource<List<Address>>> = cacheFirstFlow(
        observeLocal = { localDataSource.findByUser(idUser) },
        refreshFromRemote = { cached -> refreshFromRemote(idUser, cached) },
        toDomain = AddressEntity::toAddress
    )

    //el servidor manda: lo que ya no existe en el backend se quita de Room y lo distinto se actualiza
    private suspend fun refreshFromRemote(idUser: String, cached: List<AddressEntity>): Resource.Failure? {
        val result = remoteCall { ResponseToRequest.send { remoteDataSource.findByUser(idUser) } }
        return when (result) {
            is Resource.Success -> {
                val remote = result.data.filter { it.id != null }.map { it.toAddressEntity(idUser) }
                val remoteIds = remote.map { it.id }.toSet()
                val cachedById = cached.associateBy { it.id }
                val deletedIds = cachedById.keys.filter { it !in remoteIds }
                val upserts = remote.filter { cachedById[it.id] != it }
                if (deletedIds.isNotEmpty() || upserts.isNotEmpty()) {
                    localDataSource.sync(upserts, deletedIds)
                }
                null
            }
            is Resource.Failure -> result
            else -> Resource.Failure("No se pudo conectar con el servidor")
        }
    }

    private suspend fun selectedAddressId(): String? =
        authLocalDataSource.getSessionData().first().user?.address?.id

    // la respuesta del backend puede no traer id_user; se usa el de la petición o el de la sesión
    private suspend fun ownerOf(saved: Address, sent: Address): String =
        saved.idUser?.takeIf { it.isNotBlank() }
            ?: sent.idUser?.takeIf { it.isNotBlank() }
            ?: authLocalDataSource.getSessionData().first().user?.id?.toString().orEmpty()
}
