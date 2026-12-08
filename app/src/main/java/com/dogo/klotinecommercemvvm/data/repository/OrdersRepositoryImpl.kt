package com.dogo.klotinecommercemvvm.data.repository

import com.dogo.klotinecommercemvvm.data.dataSource.remote.service.OrdersService
import com.dogo.klotinecommercemvvm.domain.model.Order
import com.dogo.klotinecommercemvvm.domain.model.UpdateOrderStatusRequest
import com.dogo.klotinecommercemvvm.domain.repository.OrdersRepository
import com.dogo.klotinecommercemvvm.domain.util.Resource
import com.dogo.klotinecommercemvvm.domain.util.ResponseToRequest

// sin caché local: el estado del pedido siempre debe ser el del servidor
class OrdersRepositoryImpl(private val service: OrdersService) : OrdersRepository {

    override suspend fun findAll(status: String?): Resource<List<Order>> =
        ResponseToRequest.send { service.findAll(status) }

    override suspend fun findByUser(idUser: String): Resource<List<Order>> =
        ResponseToRequest.send { service.findByUser(idUser) }

    override suspend fun findById(id: Long): Resource<Order> =
        ResponseToRequest.send { service.findById(id) }

    override suspend fun updateStatus(id: Long, request: UpdateOrderStatusRequest): Resource<Order> =
        ResponseToRequest.send { service.updateStatus(id, request) }
}
