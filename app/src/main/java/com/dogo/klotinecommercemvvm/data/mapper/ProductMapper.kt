package com.dogo.klotinecommercemvvm.data.mapper

import com.dogo.klotinecommercemvvm.core.ImageUrl
import com.dogo.klotinecommercemvvm.data.dataSource.local.entity.ProductEntity
import com.dogo.klotinecommercemvvm.domain.model.Product

//las URLs de imagen se normalizan al leer (repara filas viejas de Room) y al guardar
fun ProductEntity.toProduct(): Product {
    return Product(
        id = id,
        name = name,
        description = description,
        image1 = ImageUrl.normalize(image1),
        image2 = ImageUrl.normalize(image2),
        price = price,
        idCategory = idCategory,
        imageToUpdate = null,
        available = available,
        stockStatus = stockStatus,
        phase = phase,
        effectivePrice = effectivePrice,
        launchAt = launchAt,
        presaleStartAt = presaleStartAt,
        presaleEndAt = presaleEndAt,
        presaleLeft = presaleLeft,
        priceWithTax = priceWithTax,
        appliedTaxRate = appliedTaxRate,
        activeOfferPercent = activeOfferPercent,
        activeOfferEndsAt = activeOfferEndsAt
    )
}

fun Product.toProductEntity(): ProductEntity {
    return ProductEntity(
        id = id ?: "",
        name = name,
        description = description,
        image1 = ImageUrl.normalize(image1) ?: "",
        image2 = ImageUrl.normalize(image2) ?: "",
        price = price,
        idCategory = idCategory,
        available = available,
        stockStatus = stockStatus,
        phase = phase,
        effectivePrice = effectivePrice,
        launchAt = launchAt,
        presaleStartAt = presaleStartAt,
        presaleEndAt = presaleEndAt,
        presaleLeft = presaleLeft,
        priceWithTax = priceWithTax,
        appliedTaxRate = appliedTaxRate,
        activeOfferPercent = activeOfferPercent,
        activeOfferEndsAt = activeOfferEndsAt
    )
}
