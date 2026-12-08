package com.dogo.klotinecommercemvvm.domain.repository

import com.dogo.klotinecommercemvvm.domain.model.Order
import com.dogo.klotinecommercemvvm.domain.model.UpdateOrderStatusRequest
import com.dogo.klotinecommercemvvm.domain.util.Resource

interface OrdersRepository {
    suspend fun findAll(status: String?): Resource<List<Order>>
    suspend fun findByUser(idUser: String): Resource<List<Order>>
    suspend fun findById(id: Long): Resource<Order>
    suspend fun updateStatus(id: Long, request: UpdateOrderStatusRequest): Resource<Order>
}
