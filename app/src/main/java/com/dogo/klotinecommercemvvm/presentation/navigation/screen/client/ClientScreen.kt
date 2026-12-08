package com.dogo.klotinecommercemvvm.presentation.navigation.screen.client

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.ui.graphics.vector.ImageVector
import com.dogo.klotinecommercemvvm.presentation.components.AppIcons

sealed class ClientScreen(
    val route: String,
    val title: String,
    val icon: ImageVector
    ) {

    object categoryList: ClientScreen(
        route = "client/category/list",
        title = "Categorías",
        icon = AppIcons.Category
    )

    object productList: ClientScreen(
        route = "client/product/list",
        title = "Inicio",
        icon = Icons.Default.Home
    )
    // pedidos del cliente con su estado y comprobante
    object orders: ClientScreen(
        route = "client/orders",
        title = "Pedidos",
        icon = AppIcons.Shipping
    )
    object profile: ClientScreen(
        route = "client/profile",
        title = "Perfil",
        icon = Icons.Default.Person
    )
    object profileUpdate: ClientScreen(
        route = "client/profile/update",
        title = "Perfil",
        icon = Icons.Default.Person
    )
}