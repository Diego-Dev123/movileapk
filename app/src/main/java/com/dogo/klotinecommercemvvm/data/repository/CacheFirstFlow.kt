package com.dogo.klotinecommercemvvm.data.repository

import com.dogo.klotinecommercemvvm.domain.util.Resource
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map

internal fun <E, D> cacheFirstFlow(
    observeLocal: suspend () -> Flow<List<E>>,
    refreshFromRemote: suspend (cached: List<E>) -> Resource.Failure?,
    toDomain: (E) -> D,
    emitCachedFirst: Boolean = true
): Flow<Resource<List<D>>> = flow<Resource<List<D>>> {
    val local = observeLocal()
    val cached = local.first()

    if (emitCachedFirst && cached.isNotEmpty()) {
        emit(Resource.Success(cached.map(toDomain)))
    }

    val failure = refreshFromRemote(cached)
    if (failure != null && cached.isEmpty()) {
        emit(failure)
        return@flow
    }

    emitAll(local.map { Resource.Success(it.map(toDomain)) })
}
    .distinctUntilChanged()
    .catch { error ->
        if (error is CancellationException) throw error
        emit(Resource.Failure(error.message ?: "No se pudieron cargar los datos"))
    }
    .flowOn(Dispatchers.IO)

/** Ejecuta la consulta al backend sin tragarse la cancelación de la corrutina. */
internal suspend fun <T> remoteCall(block: suspend () -> Resource<T>): Resource<T> =
    try {
        block()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Resource.Failure(com.dogo.klotinecommercemvvm.domain.util.NetworkErrors.messageOrNull(e) ?: e.message ?: "No se pudo conectar con el servidor")
    }
