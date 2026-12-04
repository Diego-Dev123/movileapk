package com.dogo.klotinecommercemvvm.domain.useCase.location

import com.dogo.klotinecommercemvvm.domain.model.SearchArea
import com.dogo.klotinecommercemvvm.domain.repository.LocationRepository

class SearchAddressUseCase(private val repository: LocationRepository) {
    suspend operator fun invoke(query: String, area: SearchArea) = repository.searchAddress(query, area)
}
