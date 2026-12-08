package com.dogo.klotinecommercemvvm.domain.useCase.shoppingBag

data class ShoppingBagUseCase(
    val add: AddUseCase,
    val delete: DeleteUseCase,
    val findAll: FindAllShoppingBagUseCase,
    val findById: FindByIdShoppingBagUseCase,
    val clear: ClearShoppingBagUseCase
    )
