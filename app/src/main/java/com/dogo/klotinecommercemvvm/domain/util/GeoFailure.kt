package com.dogo.klotinecommercemvvm.domain.util

// Códigos de Resource.Failure del servicio de direcciones y mapas (401 se conserva tal cual: sesión vencida)
object GeoFailure {
    // cuota agotada o servicio no configurado: se pasa a modo manual (escribir la dirección sin mapa ni sugerencias)
    const val UNAVAILABLE = 1001
    // sin conexión, tiempo agotado o demasiadas solicitudes seguidas: basta con reintentar
    const val TEMPORARY = 1002
    // la solicitud no era válida (texto muy corto, punto fuera de Colombia...)
    const val INVALID = 1003
}
