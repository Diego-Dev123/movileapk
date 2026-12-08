package com.dogo.klotinecommercemvvm.data.mapper

import com.dogo.klotinecommercemvvm.core.ImageUrl
import com.dogo.klotinecommercemvvm.data.dataSource.local.entity.CategoryEntity
import com.dogo.klotinecommercemvvm.domain.model.Category

//las URLs de imagen se normalizan al leer (repara filas viejas de Room) y al guardar
fun CategoryEntity.toCategory(): Category{
    return Category(
        id = id,
        name = name,
        description = description,
        image = ImageUrl.normalize(image),
        offerPercent = offerPercent,
        offerStartAt = offerStartAt,
        offerEndAt = offerEndAt
    )
}

fun Category.toCategoryEntity(): CategoryEntity{
    return CategoryEntity(
        id = id ?: "",
        name = name,
        description = description,
        image = ImageUrl.normalize(image) ?: "",
        offerPercent = offerPercent,
        offerStartAt = offerStartAt,
        offerEndAt = offerEndAt
    )
}
