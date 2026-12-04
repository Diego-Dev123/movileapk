package com.dogo.klotinecommercemvvm.domain.useCase.address

import com.dogo.klotinecommercemvvm.domain.model.Address
import com.dogo.klotinecommercemvvm.domain.repository.AddressRepository

class UpdateAddressUsecase(private val repository: AddressRepository) {

    suspend operator fun invoke(id: String, address: Address) = repository.update(id, address)
}
