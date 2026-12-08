package com.dogo.klotinecommercemvvm.data.repository

import com.dogo.klotinecommercemvvm.data.dataSource.remote.service.AdminService
import com.dogo.klotinecommercemvvm.domain.repository.AdminRepository
import com.dogo.klotinecommercemvvm.domain.util.Resource
import com.dogo.klotinecommercemvvm.domain.util.ResponseToRequest

class AdminRepositoryImpl(private val service: AdminService) : AdminRepository {
    override suspend fun users(query: String?, role: String?, active: Boolean?) = ResponseToRequest.send { service.users(query, role, active) }
    override suspend fun setActive(id: Long, value: Boolean) = ResponseToRequest.send { service.setActive(id, value) }
    override suspend fun promote(id: Long) = ResponseToRequest.send { service.promote(id) }
    override suspend fun revoke(id: Long) = ResponseToRequest.send { service.revoke(id) }
    override suspend fun audit(entity: String?, action: String?, actor: String?, from: String?, to: String?, page: Int) =
        ResponseToRequest.send { service.audit(entity, action, actor, from, to, page) }
    override suspend fun report(from: String, to: String) = ResponseToRequest.send { service.report(from, to) }

    // bytes del Excel (se guardan en Descargas desde la pantalla)
    override suspend fun exportExcel(from: String, to: String): Resource<ByteArray> =
        when (val r = ResponseToRequest.send { service.exportExcel(from, to) }) {
            is Resource.Success -> try {
                Resource.Success(r.data.bytes())
            } catch (e: Exception) {
                Resource.Failure("No se pudo descargar el archivo")
            }
            is Resource.Failure -> r
            Resource.Loading -> Resource.Loading
        }
}
