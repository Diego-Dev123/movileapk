package com.dogo.klotinecommercemvvm.data.repository

import com.dogo.klotinecommercemvvm.data.dataSource.remote.service.CartService
import com.dogo.klotinecommercemvvm.domain.model.ShoppingBagProduct
import com.dogo.klotinecommercemvvm.domain.repository.ShoppingBagRepository
import com.dogo.klotinecommercemvvm.domain.util.Resource
import com.dogo.klotinecommercemvvm.domain.util.ResponseToRequest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flow

/**
 * Carrito en el backend (tabla cart_items): cada cuenta tiene el suyo aunque compartan teléfono.
 * Se guarda en memoria la última respuesta para que todas las pantallas (icono, carrito, checkout)
 * vean el mismo estado; cada pantalla que abre el carrito vuelve a pedirlo a la BD.
 */
class ShoppingBagRepositoryImpl(private val service: CartService) : ShoppingBagRepository {

    private val items = MutableStateFlow<List<ShoppingBagProduct>?>(null)

    override suspend fun add(product: ShoppingBagProduct): Resource<Unit> =
        update(remoteCall { ResponseToRequest.send { service.setQuantity(product.id, mapOf("quantity" to product.quantity)) } })

    override suspend fun delete(id: String) {
        update(remoteCall { ResponseToRequest.send { service.remove(id) } })
    }

    override suspend fun clear() {
        remoteCall { ResponseToRequest.send { service.clear() } }
        items.value = emptyList()
    }

    override fun findAll(): Flow<List<ShoppingBagProduct>> = flow {
        refresh()
        emitAll(items.filterNotNull())
    }

    override suspend fun findById(id: String): ShoppingBagProduct? =
        (refresh() ?: items.value.orEmpty()).firstOrNull { it.id == id }

    // al cambiar de cuenta: no mostrar el carrito de la anterior mientras llega el nuevo
    override fun reset() {
        items.value = null
    }

    private suspend fun refresh(): List<ShoppingBagProduct>? {
        val result = remoteCall { ResponseToRequest.send { service.mine() } }
        return when (result) {
            is Resource.Success -> result.data.also { items.value = it }
            else -> {
                if (items.value == null) items.value = emptyList()
                null
            }
        }
    }

    private fun update(result: Resource<List<ShoppingBagProduct>>): Resource<Unit> = when (result) {
        is Resource.Success -> {
            items.value = result.data
            Resource.Success(Unit)
        }
        is Resource.Failure -> result
        else -> Resource.Failure("No se pudo actualizar el carrito")
    }
}
