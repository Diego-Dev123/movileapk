package com.dogo.klotinecommercemvvm.domain.useCase.auth

import com.dogo.klotinecommercemvvm.domain.model.Address
import com.dogo.klotinecommercemvvm.domain.repository.AuthRepository

// Guarda en la sesión la dirección de entrega elegida (null la quita)
class UpdateAddressSessionUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(address: Address?) = repository.updateAddressSession(address)
}
