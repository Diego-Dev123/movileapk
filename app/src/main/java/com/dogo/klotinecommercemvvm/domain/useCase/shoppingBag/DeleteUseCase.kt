package com.dogo.klotinecommercemvvm.domain.useCase.shoppingBag

import com.dogo.klotinecommercemvvm.domain.model.ShoppingBagProduct
import com.dogo.klotinecommercemvvm.domain.repository.ShoppingBagRepository

class DeleteUseCase(private val repository: ShoppingBagRepository) {
    suspend operator fun invoke(id: String) {
        repository.delete(id)
    }

}