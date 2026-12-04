package com.dogo.klotinecommercemvvm.domain.useCase.location

import com.dogo.klotinecommercemvvm.domain.model.SearchArea
import com.dogo.klotinecommercemvvm.domain.repository.LocationRepository

class GeocodeAddressUseCase(private val repository: LocationRepository) {
    suspend operator fun invoke(query: String, area: SearchArea) = repository.geocodeAddress(query, area)
}
