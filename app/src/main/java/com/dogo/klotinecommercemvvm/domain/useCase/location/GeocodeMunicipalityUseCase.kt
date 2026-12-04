package com.dogo.klotinecommercemvvm.domain.useCase.location

import com.dogo.klotinecommercemvvm.domain.model.GeoPoint
import com.dogo.klotinecommercemvvm.domain.repository.LocationRepository

class GeocodeMunicipalityUseCase(private val repository: LocationRepository) {
    suspend operator fun invoke(municipality: String, department: String, near: GeoPoint?) =
        repository.geocodeMunicipality(municipality, department, near)
}
