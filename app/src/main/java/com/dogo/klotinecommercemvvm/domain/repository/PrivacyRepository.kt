package com.dogo.klotinecommercemvvm.domain.repository

import com.dogo.klotinecommercemvvm.domain.model.*
import com.dogo.klotinecommercemvvm.domain.util.Resource

interface PrivacyRepository {
    suspend fun consents(): Resource<Consents>
    suspend fun updateConsents(consents: Consents): Resource<Consents>
    suspend fun history(): Resource<List<ConsentHistory>>
    suspend fun sessions(): Resource<List<ActiveSession>>
    suspend fun closeSession(id: String): Resource<Unit>
    suspend fun closeOthers(): Resource<Unit>
    suspend fun logout(): Resource<Unit>
    suspend fun export(): Resource<ByteArray>
    suspend fun deleteAccount(password: String): Resource<Unit>
}
