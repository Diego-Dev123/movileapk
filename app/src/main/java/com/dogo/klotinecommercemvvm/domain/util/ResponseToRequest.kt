package com.dogo.klotinecommercemvvm.domain.util

import com.dogo.klotinecommercemvvm.domain.model.ErrorResponse
import kotlinx.coroutines.CancellationException
import okio.IOException
import retrofit2.HttpException
import retrofit2.Response
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException


object ResponseToRequest {

    /**
     * Ejecuta la petición **dentro** del try/catch. Con `send(servicio.llamada())` la llamada se evalúa antes de entrar
     * a [send], por lo que un corte de red (ConnectException, timeout...) escapaba sin capturar y cerraba la app.
     * Usar siempre `ResponseToRequest.send { servicio.llamada() }`.
     */
    suspend fun <T> send(request: suspend () -> Response<T>): Resource<T> {
        return try {
            send(request())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            e.printStackTrace()
            Resource.Failure(friendlyMessage(e))
        }
    }

    fun <T> send(result: Response<T>): Resource<T>{
        return try {
            if(result.isSuccessful){
                Resource.Success(result.body()!!)
            } else{
                val errorResponse: ErrorResponse? = ConvertErrorBody.convert(result.errorBody())
                Resource.Failure(errorResponse?.message ?:"Error desconocido", result.code())
            }


        }catch (e: HttpException){
            e.printStackTrace()
            Resource.Failure(e.message ?:"Error Desconocido en la peticion http")
        }catch (e: IOException){
            e.printStackTrace()
            Resource.Failure(friendlyMessage(e))
        }catch (e: Exception){
            e.printStackTrace()
            Resource.Failure(e.message ?:"Error Desconocido")
        }
    }

    //mensajes entendibles en lugar de "Failed to connect to /127.0.0.1:3000"
    private fun friendlyMessage(e: Exception): String = when (e) {
        is ConnectException, is UnknownHostException ->
            "No se pudo conectar con el servidor. Verifica tu conexión."
        is SocketTimeoutException ->
            "El servidor tardó demasiado en responder. Inténtalo de nuevo."
        is IOException ->
            e.message?.takeIf { it.isNotBlank() } ?: "Verifica conexion a internet"
        else -> e.message?.takeIf { it.isNotBlank() } ?: "Error Desconocido"
    }
}
