package com.dogo.klotinecommercemvvm.data.mapper

import com.dogo.klotinecommercemvvm.data.dataSource.local.entity.AddressEntity
import com.dogo.klotinecommercemvvm.domain.model.Address

fun AddressEntity.toAddress(): Address {
    return Address(
        id = id,
        address = address,
        neighborhood = neighborhood,
        idUser = idUser,
        departmentCode = departmentCode,
        department = department,
        municipalityCode = municipalityCode,
        municipality = municipality,
        latitude = latitude,
        longitude = longitude
    )
}

// idUser explícito: algunas respuestas del backend no lo incluyen y la caché se filtra por usuario
fun Address.toAddressEntity(idUser: String = this.idUser.orEmpty()): AddressEntity {
    return AddressEntity(
        id = id ?: "",
        address = address,
        neighborhood = neighborhood,
        idUser = idUser,
        departmentCode = departmentCode,
        department = department,
        municipalityCode = municipalityCode,
        municipality = municipality,
        latitude = latitude,
        longitude = longitude
    )
}
