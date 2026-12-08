package com.dogo.klotinecommercemvvm.domain.util

import com.dogo.klotinecommercemvvm.domain.model.ErrorResponse
import kotlinx.coroutines.CancellationException
import okio.IOException
import retrofit2.HttpException
import retrofit2.Response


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

    // respuestas sin cuerpo (204): el éxito no trae datos
    suspend fun sendEmpty(request: suspend () -> Response<*>): Resource<Unit> {
        return try {
            val result = request()
            if (result.isSuccessful) Resource.Success(Unit)
            else Resource.Failure(ConvertErrorBody.convert(result.errorBody())?.message
                ?: "Error desconocido (HTTP ${result.code()})", result.code())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Resource.Failure(friendlyMessage(e))
        }
    }

    fun <T> send(result: Response<T>): Resource<T>{
        return try {
            if(result.isSuccessful){
                Resource.Success(result.body()!!)
            } else{
                val errorResponse: ErrorResponse? = ConvertErrorBody.convert(result.errorBody())
                Resource.Failure(errorResponse?.message ?:"Error desconocido (HTTP ${result.code()})", result.code())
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
    private fun friendlyMessage(e: Exception): String =
        NetworkErrors.messageOrNull(e) ?: e.message?.takeIf { it.isNotBlank() } ?: "Error Desconocido"
}
