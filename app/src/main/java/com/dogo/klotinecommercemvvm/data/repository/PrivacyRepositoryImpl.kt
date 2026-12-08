package com.dogo.klotinecommercemvvm.data.repository

import com.dogo.klotinecommercemvvm.data.dataSource.remote.service.PrivacyService
import com.dogo.klotinecommercemvvm.domain.model.Consents
import com.dogo.klotinecommercemvvm.domain.model.DeleteAccountRequest
import com.dogo.klotinecommercemvvm.domain.repository.PrivacyRepository
import com.dogo.klotinecommercemvvm.domain.util.Resource
import com.dogo.klotinecommercemvvm.domain.util.ResponseToRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class PrivacyRepositoryImpl(private val service: PrivacyService) : PrivacyRepository {
    override suspend fun consents() = ResponseToRequest.send { service.consents() }
    override suspend fun updateConsents(consents: Consents) = ResponseToRequest.send { service.updateConsents(consents) }
    override suspend fun history() = ResponseToRequest.send { service.history() }
    override suspend fun sessions() = ResponseToRequest.send { service.sessions() }
    override suspend fun closeSession(id: String) = ResponseToRequest.sendEmpty { service.closeSession(id) }
    override suspend fun closeOthers() = ResponseToRequest.sendEmpty { service.closeOthers() }
    override suspend fun logout() = ResponseToRequest.sendEmpty { service.logout() }
    override suspend fun deleteAccount(password: String) =
        ResponseToRequest.sendEmpty { service.deleteAccount(DeleteAccountRequest(password, "ELIMINAR")) }

    override suspend fun export(): Resource<ByteArray> = withContext(Dispatchers.IO) {
        when (val r = ResponseToRequest.send { service.export() }) {
            is Resource.Success -> runCatching { Resource.Success(r.data.bytes()) }
                .getOrElse { Resource.Failure("No se pudo descargar el archivo") }
            is Resource.Failure -> r
            Resource.Loading -> Resource.Loading
        }
    }
}
