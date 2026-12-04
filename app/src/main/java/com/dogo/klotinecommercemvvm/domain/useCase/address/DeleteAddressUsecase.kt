package com.dogo.klotinecommercemvvm.domain.useCase.address

import com.dogo.klotinecommercemvvm.domain.repository.AddressRepository

class DeleteAddressUsecase(private val repository: AddressRepository) {

    suspend operator fun invoke(id: String) = repository.delete(id)
}
