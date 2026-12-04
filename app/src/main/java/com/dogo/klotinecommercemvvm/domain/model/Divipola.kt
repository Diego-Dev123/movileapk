package com.dogo.klotinecommercemvvm.domain.model

// División político-administrativa de Colombia (DIVIPOLA del DANE). Los datos vienen de assets/divipola.json,
// generado desde el conjunto abierto "DIVIPOLA - Códigos municipios" de datos.gov.co.

data class Department(
    val code: String,          // 2 dígitos, p. ej. "05"
    val name: String,
    val municipalities: List<Municipality>
)

data class Municipality(
    val code: String,          // 5 dígitos; empieza por el código del departamento, p. ej. "05001"
    val name: String,
    val lat: Double,           // centro aproximado del municipio: sirve para ubicar el mapa
    val lng: Double
)
