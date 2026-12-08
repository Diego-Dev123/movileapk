package com.dogo.klotinecommercemvvm.presentation.screens.admin.home.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import com.dogo.klotinecommercemvvm.notification.OrderBadges
import com.dogo.klotinecommercemvvm.notification.SupportBadges
import com.dogo.klotinecommercemvvm.presentation.components.BottomTab
import com.dogo.klotinecommercemvvm.presentation.components.RoleBottomBar
import com.dogo.klotinecommercemvvm.presentation.navigation.screen.admin.AdminScreen

@Composable
fun AdminButtonBar(navController: NavHostController) {
    // pedidos por empacar y mensajes de clientes sin leer (dentro de Gestión)
    val orders by OrderBadges.count.collectAsState()
    val support by SupportBadges.unread.collectAsState()
    val returns by com.dogo.klotinecommercemvvm.notification.ReturnBadges.pending.collectAsState()
    val tabs = listOf(AdminScreen.categoryList, AdminScreen.orders, AdminScreen.tools, AdminScreen.profile).map {
        BottomTab(
            it.route, it.title, it.icon,
            badge = when (it) {
                AdminScreen.orders -> orders
                AdminScreen.tools -> support + returns
                else -> 0
            }
        )
    }
    RoleBottomBar(navController, tabs)
}
