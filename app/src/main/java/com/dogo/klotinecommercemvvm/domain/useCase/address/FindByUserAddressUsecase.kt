package com.dogo.klotinecommercemvvm.domain.useCase.address

import com.dogo.klotinecommercemvvm.domain.model.Address
import com.dogo.klotinecommercemvvm.domain.repository.AddressRepository

class FindByUserAddressUsecase(private val repository: AddressRepository) {

    suspend operator fun invoke(idUser: String) = repository.findByUser(idUser)
}