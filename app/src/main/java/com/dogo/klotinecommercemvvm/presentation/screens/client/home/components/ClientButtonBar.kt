package com.dogo.klotinecommercemvvm.presentation.screens.client.home.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import com.dogo.klotinecommercemvvm.notification.OrderBadges
import com.dogo.klotinecommercemvvm.notification.SupportBadges
import com.dogo.klotinecommercemvvm.presentation.components.BottomTab
import com.dogo.klotinecommercemvvm.presentation.components.RoleBottomBar
import com.dogo.klotinecommercemvvm.presentation.navigation.screen.client.ClientScreen

@Composable
fun ClientButtonBar(navController: NavHostController) {
    // pedidos con novedades y mensajes de soporte sin leer
    val orders by OrderBadges.count.collectAsState()
    val support by SupportBadges.unread.collectAsState()
    val tabs = listOf(ClientScreen.productList, ClientScreen.categoryList, ClientScreen.orders, ClientScreen.profile).map {
        BottomTab(
            it.route, it.title, it.icon,
            badge = when (it) {
                ClientScreen.orders -> orders
                ClientScreen.profile -> support
                else -> 0
            }
        )
    }
    RoleBottomBar(navController, tabs)
}
