package com.dogo.klotinecommercemvvm.data.repository

import android.util.Log
import com.dogo.klotinecommercemvvm.data.dataSource.local.DeviceLocationDataSource
import com.dogo.klotinecommercemvvm.data.dataSource.local.DivipolaLocalDataSource
import com.dogo.klotinecommercemvvm.data.dataSource.remote.GeoRemoteDataSource
import com.dogo.klotinecommercemvvm.data.dataSource.remote.dto.GeoPlaceDto
import com.dogo.klotinecommercemvvm.domain.model.Department
import com.dogo.klotinecommercemvvm.domain.model.DeviceLocation
import com.dogo.klotinecommercemvvm.domain.model.GeoPlace
import com.dogo.klotinecommercemvvm.domain.model.GeoPoint
import com.dogo.klotinecommercemvvm.domain.model.SearchArea
import com.dogo.klotinecommercemvvm.domain.repository.LocationRepository
import com.dogo.klotinecommercemvvm.domain.util.GeoFailure
import com.dogo.klotinecommercemvvm.domain.util.GeoUtils
import com.dogo.klotinecommercemvvm.domain.util.Resource
import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import kotlinx.coroutines.CancellationException
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException
import java.util.Locale

class LocationRepositoryImpl(
    private val divipolaLocalDataSource: DivipolaLocalDataSource,
    private val geoRemoteDataSource: GeoRemoteDataSource,
    private val deviceLocationDataSource: DeviceLocationDataSource
) : LocationRepository {

    // caché de la sesión: volver a escribir lo mismo o mover el marcador al mismo punto no repite la solicitud
    private val suggestionsCache = LruMap<String, List<GeoPlace>>(40)
    private val reverseCache = LruMap<String, GeoPlace?>(60)
    private val municipalityCache = LruMap<String, GeoPlace?>(40)

    override suspend fun getDepartments(): Resource<List<Department>> = try {
        Resource.Success(divipolaLocalDataSource.getDepartments())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.w(TAG, "No se pudo leer DIVIPOLA", e)
        Resource.Failure("No se pudo cargar la lista de departamentos")
    }

    override suspend fun searchAddress(query: String, area: SearchArea): Resource<List<GeoPlace>> {
        val key = listOf("ac", query.lowercase(Locale.ROOT), area.municipality, area.department, area.near?.key(2)).joinToString("|")
        synchronized(suggestionsCache) { suggestionsCache[key] }?.let { return Resource.Success(it) }
        return call { geoRemoteDataSource.autocomplete(query, area) }.mapSuccess { list ->
            list.orEmpty().mapNotNull(GeoPlaceDto::toDomain).also { synchronized(suggestionsCache) { suggestionsCache[key] = it } }
        }
    }

    override suspend fun geocodeAddress(query: String, area: SearchArea): Resource<GeoPlace?> =
        call { geoRemoteDataSource.search(query, area) }.mapSuccess { list ->
            list.orEmpty().firstNotNullOfOrNull(GeoPlaceDto::toDomain)
        }

    override suspend fun geocodeMunicipality(municipality: String, department: String, near: GeoPoint?): Resource<GeoPlace?> {
        val key = "$municipality|$department"
        synchronized(municipalityCache) {
            if (municipalityCache.containsKey(key)) return Resource.Success(municipalityCache[key])
        }
        val wanted = GeoUtils.normalizeName(municipality)
        return call { geoRemoteDataSource.search(municipality, SearchArea(near, null, department), cityOnly = true) }
            .mapSuccess { list ->
                // solo un resultado con el mismo nombre y cerca del centro de DIVIPOLA: evita homónimos de otra región
                list.orEmpty().mapNotNull(GeoPlaceDto::toDomain).firstOrNull { place ->
                    val sameName = (place.localityNames + listOfNotNull(place.municipality, place.label)).any {
                        val name = GeoUtils.normalizeName(it)
                        name == wanted || wanted.endsWith(" $name") || name.endsWith(" $wanted")
                    }
                    sameName && (near == null || GeoUtils.distanceKm(near, place.point) <= MUNICIPALITY_MAX_KM)
                }.also { synchronized(municipalityCache) { municipalityCache[key] = it } }
            }
    }

    override suspend fun reverseGeocode(point: GeoPoint): Resource<GeoPlace?> {
        val key = point.key(4)
        synchronized(reverseCache) {
            if (reverseCache.containsKey(key)) return Resource.Success(reverseCache[key])
        }
        return call(notFoundIsEmpty = true) { geoRemoteDataSource.reverse(point) }.mapSuccess { dto ->
            dto?.toDomain().also { synchronized(reverseCache) { reverseCache[key] = it } }
        }
    }

    override suspend fun getCurrentLocation(): Resource<DeviceLocation> {
        if (!deviceLocationDataSource.hasPermission()) {
            return Resource.Failure("Permite el acceso a la ubicación para usar esta opción")
        }
        if (!deviceLocationDataSource.isLocationEnabled()) {
            return Resource.Failure("Activa la ubicación (GPS) del dispositivo e inténtalo de nuevo")
        }
        val location = deviceLocationDataSource.getCurrentLocation()
            ?: return Resource.Failure("No se pudo obtener tu ubicación. Inténtalo de nuevo o mueve el mapa.")
        if (!GeoUtils.isInsideColombia(location.point)) {
            return Resource.Failure("Tu ubicación actual está fuera de Colombia. Busca la dirección o mueve el mapa.")
        }
        return Resource.Success(location)
    }

    // Ejecuta la solicitud y traduce los errores del servicio de mapas a mensajes y códigos de GeoFailure
    private suspend fun <T> call(notFoundIsEmpty: Boolean = false, request: suspend () -> Response<T>): Resource<T?> = try {
        val response = request()
        when {
            response.isSuccessful -> Resource.Success(response.body())
            notFoundIsEmpty && response.code() == 404 -> Resource.Success(null)
            else -> failureFor(response)
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: SocketTimeoutException) {
        Resource.Failure("El servicio de direcciones tardó demasiado. Inténtalo de nuevo.", GeoFailure.TEMPORARY)
    } catch (e: IOException) {
        Resource.Failure("Sin conexión con el servidor. Puedes escribir la dirección manualmente.", GeoFailure.TEMPORARY)
    } catch (e: Exception) {
        Log.w(TAG, "Error inesperado en el servicio de direcciones: ${e.javaClass.simpleName}")
        Resource.Failure("No se pudo consultar el servicio de direcciones.", GeoFailure.TEMPORARY)
    }

    private fun failureFor(response: Response<*>): Resource.Failure {
        val body = runCatching { response.errorBody()?.string() }.getOrNull()
        val error = body?.let { runCatching { Gson().fromJson(it, GeoErrorBody::class.java) }.getOrNull() }
        val message = error?.message?.takeIf { it.isNotBlank() }
        val code = when {
            response.code() == 401 -> 401
            error?.code == "GEO_QUOTA_EXCEEDED" || error?.code == "GEO_NOT_CONFIGURED" ||
                error?.code == "GEO_PROVIDER_REJECTED" -> GeoFailure.UNAVAILABLE
            response.code() == 400 -> GeoFailure.INVALID
            else -> GeoFailure.TEMPORARY
        }
        return Resource.Failure(
            message ?: when (code) {
                401 -> "Tu sesión venció. Vuelve a iniciar sesión."
                GeoFailure.UNAVAILABLE -> "El servicio de mapas no está disponible. Escribe la dirección manualmente."
                else -> "No se pudo consultar el servicio de direcciones."
            },
            code
        )
    }

    private data class GeoErrorBody(
        @SerializedName("message") val message: String?,
        @SerializedName("code") val code: String?
    )

    private fun GeoPoint.key(decimals: Int) = String.format(Locale.ROOT, "%.${decimals}f,%.${decimals}f", latitude, longitude)

    private inline fun <T, R> Resource<T>.mapSuccess(transform: (T) -> R): Resource<R> = when (this) {
        is Resource.Success -> Resource.Success(transform(data))
        is Resource.Failure -> this
        Resource.Loading -> Resource.Loading
    }

    // LinkedHashMap en orden de acceso que descarta la entrada menos usada
    private class LruMap<K, V>(private val maxEntries: Int) : LinkedHashMap<K, V>(16, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<K, V>?): Boolean = size > maxEntries
    }

    private companion object {
        const val TAG = "LocationRepository"
        const val MUNICIPALITY_MAX_KM = 40.0
    }
}
