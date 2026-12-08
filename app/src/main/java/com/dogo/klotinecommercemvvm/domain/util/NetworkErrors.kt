package com.dogo.klotinecommercemvvm.domain.util

import java.io.IOException
import java.io.InterruptedIOException
import java.net.ConnectException
import java.net.NoRouteToHostException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

/** Mensajes únicos para los fallos de red: sin internet se le pide al usuario que se conecte. */
object NetworkErrors {

    const val NO_INTERNET = "Sin conexión a internet. Conéctate a internet e inténtalo de nuevo."
    const val TIMEOUT = "El servidor está tardando en responder. Revisa tu conexión a internet e inténtalo de nuevo."
    const val GENERIC = "No se pudo comunicar con el servidor. Revisa tu conexión a internet e inténtalo de nuevo."

    /** null si [e] no es un error de red. */
    fun messageOrNull(e: Throwable): String? = when (e) {
        // sin red el DNS falla primero (UnknownHost); ConnectException/NoRoute = no hay ruta al servidor
        is UnknownHostException, is NoRouteToHostException, is ConnectException -> NO_INTERNET
        is SocketTimeoutException -> TIMEOUT
        is InterruptedIOException -> TIMEOUT // timeout total de la llamada
        is IOException -> GENERIC
        else -> null
    }
}
