package com.dogo.klotinecommercemvvm.domain.useCase.address

data class AddressUseCase(
    val createAddress: CreateAddressUsecase,
    val updateAddress: UpdateAddressUsecase,
    val findByUserAddress: FindByUserAddressUsecase,
    val deleteAddress: DeleteAddressUsecase
)
