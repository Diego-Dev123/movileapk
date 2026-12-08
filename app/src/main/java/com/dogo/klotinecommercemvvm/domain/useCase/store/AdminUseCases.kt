package com.dogo.klotinecommercemvvm.domain.useCase.store

import com.dogo.klotinecommercemvvm.domain.repository.AdminRepository

// usuarios, auditoría y reportes del administrador
class AdminUseCases(private val repository: AdminRepository) {
    suspend fun users(query: String? = null, role: String? = null, active: Boolean? = null) = repository.users(query, role, active)
    suspend fun setActive(id: Long, value: Boolean) = repository.setActive(id, value)
    suspend fun promote(id: Long) = repository.promote(id)
    suspend fun revoke(id: Long) = repository.revoke(id)
    suspend fun audit(entity: String?, action: String?, actor: String?, from: String?, to: String?, page: Int) =
        repository.audit(entity, action, actor, from, to, page)
    suspend fun report(from: String, to: String) = repository.report(from, to)
    suspend fun exportExcel(from: String, to: String) = repository.exportExcel(from, to)
}
