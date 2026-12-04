package com.dogo.klotinecommercemvvm.domain.useCase.shoppingBag

import com.dogo.klotinecommercemvvm.domain.repository.ShoppingBagRepository

class FindByIdShoppingBagUseCase(private val repository: ShoppingBagRepository) {

    suspend operator fun invoke(id: String) = repository.findById(id)
}