package com.dogo.klotinecommercemvvm.domain.repository

import com.dogo.klotinecommercemvvm.domain.model.ShoppingBagProduct
import com.dogo.klotinecommercemvvm.domain.util.Resource
import kotlinx.coroutines.flow.Flow

interface ShoppingBagRepository {

    // fija la cantidad del producto en el carrito del backend
    suspend fun add (product: ShoppingBagProduct): Resource<Unit>
    suspend fun delete (id: String)
    // vacía el carrito (pago aprobado)
    suspend fun clear()
    fun findAll(): Flow<List<ShoppingBagProduct>>

    suspend fun findById(id: String): ShoppingBagProduct?
    // olvida el carrito en memoria (cambio de cuenta)
    fun reset()
}