package com.dogo.klotinecommercemvvm.presentation.navigation.screen.admin

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.ui.graphics.vector.ImageVector
import com.dogo.klotinecommercemvvm.presentation.components.AppIcons

sealed class AdminScreen(
    val route: String,
    val title: String,
    val icon: ImageVector
    ) {

    object categoryList: AdminScreen(
        route = "admin/category/list",
        title = "Categorías",
        icon = AppIcons.Category
    )

//    object productList: AdminScreen(
//        route = "admin/product/list",
//        title = "Productos",
//        icon = Icons.Default.ThumbUp
//    )
    // pedidos pagados, empacando, en camino y entregados (con sus comprobantes)
    object orders: AdminScreen(
        route = "admin/orders",
        title = "Pedidos",
        icon = AppIcons.Shipping
    )

    // panel con inventario, cupones, IVA, papelera...
    object tools: AdminScreen(
        route = "admin/tools",
        title = "Gestión",
        icon = AppIcons.Package
    )

    object trash: AdminScreen(
        route = "admin/trash",
        title = "Papelera",
        icon = Icons.Outlined.Delete
    )

    object profile: AdminScreen(
        route = "admin/profile",
        title = "Perfil",
        icon = Icons.Default.Person
    )


}