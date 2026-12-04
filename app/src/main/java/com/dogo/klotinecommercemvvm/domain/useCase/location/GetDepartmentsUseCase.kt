package com.dogo.klotinecommercemvvm.domain.useCase.location

import com.dogo.klotinecommercemvvm.domain.repository.LocationRepository

class GetDepartmentsUseCase(private val repository: LocationRepository) {

    suspend operator fun invoke() = repository.getDepartments()
}
