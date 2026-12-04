package com.dogo.klotinecommercemvvm.domain.useCase.location

import com.dogo.klotinecommercemvvm.domain.repository.LocationRepository

class GetCurrentLocationUseCase(private val repository: LocationRepository) {

    suspend operator fun invoke() = repository.getCurrentLocation()
}
