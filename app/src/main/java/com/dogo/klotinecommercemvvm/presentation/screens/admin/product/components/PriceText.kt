package com.dogo.klotinecommercemvvm.presentation.screens.admin.product.components

// 0.0 -> "" y 15000.0 -> "15000" para que el campo no muestre decimales sobrantes
fun priceText(value: Double): String = when {
    value == 0.0 -> ""
    value % 1.0 == 0.0 -> value.toLong().toString()
    else -> value.toString()
}
