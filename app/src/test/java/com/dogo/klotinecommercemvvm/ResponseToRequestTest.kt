package com.dogo.klotinecommercemvvm

import com.dogo.klotinecommercemvvm.domain.util.Resource
import com.dogo.klotinecommercemvvm.domain.util.ResponseToRequest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import retrofit2.Response
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

/**
 * Regresión del cierre de la app al crear/editar con el servidor inalcanzable:
 * la petición se evaluaba fuera del try/catch y la ConnectException tumbaba el proceso.
 */
class ResponseToRequestTest {

    private fun <T> send(block: suspend () -> Response<T>) = runBlocking { ResponseToRequest.send(block) }

    @Test
    fun `una respuesta exitosa se devuelve como Success`() {
        val result = send { Response.success("ok") }
        assertEquals(Resource.Success("ok"), result)
    }

    @Test
    fun `ConnectException ya no escapa y se convierte en Failure legible`() {
        val result = send<String> { throw ConnectException("Failed to connect to /127.0.0.1:3000") }
        assertTrue(result is Resource.Failure)
        assertEquals(
            "No se pudo conectar con el servidor. Verifica tu conexión.",
            (result as Resource.Failure).message
        )
    }

    @Test
    fun `host desconocido tambien es un Failure de conexion`() {
        val result = send<String> { throw UnknownHostException("api.example.com") }
        assertTrue((result as Resource.Failure).message.startsWith("No se pudo conectar"))
    }

    @Test
    fun `timeout produce un mensaje propio`() {
        val result = send<String> { throw SocketTimeoutException("timeout") }
        assertTrue((result as Resource.Failure).message.contains("tardó demasiado"))
    }

    @Test
    fun `una excepcion cualquiera tambien es Failure y conserva su mensaje`() {
        val result = send<String> { throw IllegalStateException("archivo inexistente") }
        assertEquals("archivo inexistente", (result as Resource.Failure).message)
    }

    @Test
    fun `la cancelacion de la corrutina no se traga`() {
        try {
            send<String> { throw CancellationException("cancelada") }
            fail("la CancellationException debía propagarse")
        } catch (e: CancellationException) {
            assertEquals("cancelada", e.message)
        }
    }
}
