package com.dogo.klotinecommercemvvm.presentation.screens.client.address.create.mapper

import com.dogo.klotinecommercemvvm.domain.model.Address
import com.dogo.klotinecommercemvvm.presentation.screens.client.address.create.ClientAddressCreateState

fun ClientAddressCreateState.toAddress(): Address {
    return Address(
        address = address,
        neighborhood = neighborhood,
        idUser = idUser
    )
}
