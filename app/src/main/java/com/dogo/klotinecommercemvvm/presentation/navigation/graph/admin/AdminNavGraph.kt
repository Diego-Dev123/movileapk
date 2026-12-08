package com.dogo.klotinecommercemvvm.presentation.navigation.graph.admin

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.dogo.klotinecommercemvvm.presentation.navigation.Graph
import com.dogo.klotinecommercemvvm.presentation.navigation.graph.orders.OrdersNavGraph
import com.dogo.klotinecommercemvvm.presentation.navigation.graph.profile.ProfileNavGraph
import com.dogo.klotinecommercemvvm.presentation.screens.orders.list.OrdersListScreen
import com.dogo.klotinecommercemvvm.presentation.navigation.screen.admin.AdminCategoryScreen
import com.dogo.klotinecommercemvvm.presentation.navigation.screen.admin.AdminScreen
import com.dogo.klotinecommercemvvm.presentation.navigation.transition.WarmTransitions
import com.dogo.klotinecommercemvvm.presentation.screens.admin.Category.list.AdminCategoryListScreen
import com.dogo.klotinecommercemvvm.presentation.screens.admin.product.list.AdminProductListScreen
import com.dogo.klotinecommercemvvm.presentation.screens.admin.trash.AdminTrashScreen
import com.dogo.klotinecommercemvvm.presentation.screens.profile.info.ProfileScreen

@Composable
fun AdminNavGraph(navController: NavHostController){
    NavHost(
        navController = navController,
        route = Graph.ADMIN,
        startDestination = AdminScreen.categoryList.route
    ){
//        composable(route = AdminScreen.productList.route){
//            AdminProductListScreen()
//        }
        composable(
            route = AdminScreen.categoryList.route,
            //solo al entrar/volver de los productos de una categoría
            exitTransition = {
                if (targetState.destination.route == AdminCategoryScreen.ProductList.route) WarmTransitions.exit else null
            },
            popEnterTransition = {
                if (initialState.destination.route == AdminCategoryScreen.ProductList.route) WarmTransitions.popEnter else null
            }
        ){
            AdminCategoryListScreen(navController)
        }
        composable(route = AdminScreen.trash.route){
            AdminTrashScreen()
        }
        composable(route = AdminScreen.profile.route){
            ProfileScreen(navController)
        }

        composable(route = AdminScreen.orders.route){
            OrdersListScreen(navController, admin = true)
        }
        OrdersNavGraph(navController, isAdmin = true)
        AdminToolsNavGraph(navController)

        ProfileNavGraph(navController)
        AdminCategoryNavGraph(navController)
    }
}