package com.dogo.klotinecommercemvvm.presentation.screens.client.address.form.mapper

import com.dogo.klotinecommercemvvm.domain.model.Address
import com.dogo.klotinecommercemvvm.domain.util.GeoUtils
import com.dogo.klotinecommercemvvm.presentation.screens.client.address.form.AddressFormValidator
import com.dogo.klotinecommercemvvm.presentation.screens.client.address.form.ClientAddressFormState

fun ClientAddressFormState.toAddress(): Address {
    return Address(
        id = id,
        address = AddressFormValidator.normalize(address),
        neighborhood = AddressFormValidator.normalize(neighborhood),
        idUser = idUser,
        departmentCode = department?.code,
        department = department?.name,
        municipalityCode = municipality?.code,
        municipality = municipality?.name,
        latitude = location?.latitude?.let(GeoUtils::round),
        longitude = location?.longitude?.let(GeoUtils::round)
    )
}
