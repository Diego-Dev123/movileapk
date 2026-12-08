package com.dogo.klotinecommercemvvm.domain.useCase.orders

import com.dogo.klotinecommercemvvm.domain.model.UpdateOrderStatusRequest
import com.dogo.klotinecommercemvvm.domain.repository.OrdersRepository

data class OrdersUseCase(
    val findAll: FindAllOrdersUseCase,
    val findByUser: FindOrdersByUserUseCase,
    val findById: FindOrderByIdUseCase,
    val updateStatus: UpdateOrderStatusUseCase
)

// admin: todos los pedidos, opcionalmente filtrados por estado
class FindAllOrdersUseCase(private val repository: OrdersRepository) {
    suspend operator fun invoke(status: String? = null) = repository.findAll(status)
}

class FindOrdersByUserUseCase(private val repository: OrdersRepository) {
    suspend operator fun invoke(idUser: String) = repository.findByUser(idUser)
}

class FindOrderByIdUseCase(private val repository: OrdersRepository) {
    suspend operator fun invoke(id: Long) = repository.findById(id)
}

class UpdateOrderStatusUseCase(private val repository: OrdersRepository) {
    suspend operator fun invoke(id: Long, request: UpdateOrderStatusRequest) = repository.updateStatus(id, request)
}
