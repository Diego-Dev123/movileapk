package com.dogo.klotinecommercemvvm.core

import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

// el backend rechazó el token (cuenta desactivada, permisos cambiados o sesión cerrada en remoto)
object SessionEvents {
    private val _expired = MutableSharedFlow<String?>(extraBufferCapacity = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST)
    val expired = _expired.asSharedFlow()

    // [message] reemplaza el aviso por defecto (p. ej. cuenta eliminada)
    fun expire(message: String? = null) {
        _expired.tryEmit(message)
    }
}
