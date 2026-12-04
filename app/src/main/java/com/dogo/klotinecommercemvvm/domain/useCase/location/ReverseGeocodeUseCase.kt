package com.dogo.klotinecommercemvvm.domain.useCase.location

import com.dogo.klotinecommercemvvm.domain.model.GeoPoint
import com.dogo.klotinecommercemvvm.domain.repository.LocationRepository

class ReverseGeocodeUseCase(private val repository: LocationRepository) {
    suspend operator fun invoke(point: GeoPoint) = repository.reverseGeocode(point)
}
