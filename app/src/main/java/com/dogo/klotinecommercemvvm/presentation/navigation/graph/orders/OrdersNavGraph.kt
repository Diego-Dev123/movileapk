package com.dogo.klotinecommercemvvm.presentation.navigation.graph.orders

import com.dogo.klotinecommercemvvm.presentation.navigation.graph.postsale.PostSaleNavGraph
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.dogo.klotinecommercemvvm.presentation.navigation.screen.orders.OrdersScreen
import com.dogo.klotinecommercemvvm.presentation.screens.orders.detail.OrderDetailScreen
import com.dogo.klotinecommercemvvm.presentation.screens.settings.SettingsScreen

// detalle de pedido y ajustes: los registran el NavHost del cliente y el del admin
fun NavGraphBuilder.OrdersNavGraph(navController: NavHostController, isAdmin: Boolean) {
    composable(
        route = OrdersScreen.detail.route,
        arguments = listOf(
            navArgument(OrdersScreen.ARG_ORDER_ID) { type = NavType.LongType },
            navArgument(OrdersScreen.ARG_ADMIN) { type = NavType.BoolType; defaultValue = isAdmin },
            navArgument(OrdersScreen.ARG_FROM_PAYMENT) { type = NavType.BoolType; defaultValue = false },
            navArgument(OrdersScreen.ARG_STATUS) { type = NavType.StringType; defaultValue = "" }
        )
    ) {
        OrderDetailScreen(navController)
    }

    composable(route = OrdersScreen.settings.route) {
        SettingsScreen(navController, isAdmin = isAdmin)
    }

    PostSaleNavGraph(navController, isAdmin)

    if (!isAdmin) composable(route = OrdersScreen.myLists.route) {
        com.dogo.klotinecommercemvvm.presentation.screens.client.lists.MyListsScreen(navController)
    }
}
