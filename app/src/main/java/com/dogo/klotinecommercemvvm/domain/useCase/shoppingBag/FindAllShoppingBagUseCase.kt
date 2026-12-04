package com.dogo.klotinecommercemvvm.domain.useCase.shoppingBag

import com.dogo.klotinecommercemvvm.domain.repository.ShoppingBagRepository

class FindAllShoppingBagUseCase(private val repository: ShoppingBagRepository) {

    operator fun invoke() = repository.findAll()
}