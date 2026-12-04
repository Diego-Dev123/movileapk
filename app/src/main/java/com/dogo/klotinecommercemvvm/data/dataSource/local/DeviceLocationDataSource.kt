package com.dogo.klotinecommercemvvm.data.dataSource.local

import com.dogo.klotinecommercemvvm.domain.model.DeviceLocation

interface DeviceLocationDataSource {

    fun hasPermission(): Boolean

    // false cuando el usuario solo concedió la ubicación aproximada
    fun hasPrecisePermission(): Boolean

    fun isLocationEnabled(): Boolean

    // posición actual (Fused Location Provider); null si no se pudo obtener a tiempo
    suspend fun getCurrentLocation(): DeviceLocation?
}
