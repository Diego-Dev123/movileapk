package com.dogo.klotinecommercemvvm.domain.useCase.location

data class LocationUseCase(
    val getDepartments: GetDepartmentsUseCase,
    val searchAddress: SearchAddressUseCase,
    val geocodeAddress: GeocodeAddressUseCase,
    val geocodeMunicipality: GeocodeMunicipalityUseCase,
    val reverseGeocode: ReverseGeocodeUseCase,
    val getCurrentLocation: GetCurrentLocationUseCase
)
