package com.dogo.klotinecommercemvvm.domain.useCase.privacy

import com.dogo.klotinecommercemvvm.domain.model.Consents
import com.dogo.klotinecommercemvvm.domain.repository.PrivacyRepository

class PrivacyUseCases(private val repository: PrivacyRepository) {
    suspend fun consents() = repository.consents()
    suspend fun updateConsents(consents: Consents) = repository.updateConsents(consents)
    suspend fun history() = repository.history()
    suspend fun sessions() = repository.sessions()
    suspend fun closeSession(id: String) = repository.closeSession(id)
    suspend fun closeOthers() = repository.closeOthers()
    suspend fun logout() = repository.logout()
    suspend fun export() = repository.export()
    suspend fun deleteAccount(password: String) = repository.deleteAccount(password)
}
