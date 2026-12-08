package com.dogo.klotinecommercemvvm.data.repository

import com.dogo.klotinecommercemvvm.data.dataSource.local.AuthLocalDataSource
import com.dogo.klotinecommercemvvm.data.dataSource.remote.AddressRemoteDataSource
import com.dogo.klotinecommercemvvm.domain.model.Address
import com.dogo.klotinecommercemvvm.domain.repository.AddressRepository
import com.dogo.klotinecommercemvvm.domain.util.Resource
import com.dogo.klotinecommercemvvm.domain.util.ResponseToRequest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map

/**
 * Direcciones del usuario: siempre salen del backend (BD), nunca de una copia en el teléfono,
 * así varias cuentas en el mismo celular no se mezclan. La última lista se guarda en memoria
 * (por usuario) para que crear, editar o borrar actualice la pantalla sin volver a consultar.
 */
class AddressRepositoryImpl(
    private val remoteDataSource: AddressRemoteDataSource,
    private val authLocalDataSource: AuthLocalDataSource
) : AddressRepository {

    private data class Snapshot(val userId: String, val list: List<Address>)

    private val current = MutableStateFlow<Snapshot?>(null)

    override suspend fun create(address: Address): Resource<Address> {
        val result = ResponseToRequest.send { remoteDataSource.create(address) }
        if (result is Resource.Success) upsert(result.data)
        return result
    }

    override suspend fun update(id: String, address: Address): Resource<Address> {
        val result = ResponseToRequest.send { remoteDataSource.update(id, address) }
        if (result is Resource.Success) {
            val saved = result.data.let { if (it.id == null) it.copy(id = id) else it }
            upsert(saved)
            // si es la dirección de entrega de la sesión, la sesión guarda la versión editada
            if (selectedAddressId() == id) authLocalDataSource.updateAddress(saved)
        }
        return result
    }

    override suspend fun delete(id: String): Resource<Boolean> {
        val result = ResponseToRequest.send { remoteDataSource.delete(id) }
        if (result is Resource.Success) {
            current.value = current.value?.let { it.copy(list = it.list.filterNot { a -> a.id == id }) }
            // una dirección eliminada no puede quedar como dirección de entrega
            if (selectedAddressId() == id) authLocalDataSource.updateAddress(null)
        }
        return result
    }

    // cada vez que una pantalla abre la lista se consulta el backend; luego sigue los cambios locales
    override suspend fun findByUser(idUser: String): Flow<Resource<List<Address>>> = flow {
        emit(Resource.Loading)
        val result = remoteCall { ResponseToRequest.send { remoteDataSource.findByUser(idUser) } }
        when (result) {
            is Resource.Success -> current.value = Snapshot(idUser, result.data.filter { it.id != null })
            is Resource.Failure -> {
                emit(result)
                return@flow
            }
            else -> {
                emit(Resource.Failure("No se pudo conectar con el servidor"))
                return@flow
            }
        }
        emitAll(current.filter { it?.userId == idUser }.map { Resource.Success(it!!.list) })
    }

    private suspend fun upsert(saved: Address) {
        val owner = authLocalDataSource.getSessionData().first().user?.id?.toString() ?: return
        val snapshot = current.value?.takeIf { it.userId == owner } ?: return
        val exists = snapshot.list.any { it.id == saved.id }
        current.value = snapshot.copy(
            list = if (exists) snapshot.list.map { if (it.id == saved.id) saved else it } else snapshot.list + saved
        )
    }

    private suspend fun selectedAddressId(): String? =
        authLocalDataSource.getSessionData().first().user?.address?.id
}
