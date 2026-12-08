package com.dogo.klotinecommercemvvm.domain.repository

import com.dogo.klotinecommercemvvm.domain.model.AdminUser
import com.dogo.klotinecommercemvvm.domain.model.AuditEntry
import com.dogo.klotinecommercemvvm.domain.model.ReportSummary
import com.dogo.klotinecommercemvvm.domain.util.Resource

interface AdminRepository {
    suspend fun users(query: String?, role: String?, active: Boolean?): Resource<List<AdminUser>>
    suspend fun setActive(id: Long, value: Boolean): Resource<AdminUser>
    suspend fun promote(id: Long): Resource<AdminUser>
    suspend fun revoke(id: Long): Resource<AdminUser>
    suspend fun audit(entity: String?, action: String?, actor: String?, from: String?, to: String?, page: Int): Resource<List<AuditEntry>>
    suspend fun report(from: String, to: String): Resource<ReportSummary>
    suspend fun exportExcel(from: String, to: String): Resource<ByteArray>
}
