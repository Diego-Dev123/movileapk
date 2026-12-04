package com.dogo.klotinecommercemvvm.data.mapper

import com.dogo.klotinecommercemvvm.core.ImageUrl
import com.dogo.klotinecommercemvvm.data.dataSource.local.entity.ProductEntity
import com.dogo.klotinecommercemvvm.data.dataSource.local.entity.ShoppingBagEntity
import com.dogo.klotinecommercemvvm.domain.model.Product
import com.dogo.klotinecommercemvvm.domain.model.ShoppingBagProduct

fun ShoppingBagProduct.toEntity(): ShoppingBagEntity {
    return ShoppingBagEntity(
        id = id,
        name = name,
        image1 = image1,
        price = price,
        idCategory = idCategory,
        quantity = quantity
    )
}

fun ShoppingBagEntity.toShoppingBagProduct(): ShoppingBagProduct{
    return ShoppingBagProduct(
        id = id,
        name = name,
        image1 = image1,
        price = price,
        idCategory = idCategory,
        quantity = quantity
    )
}
