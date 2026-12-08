package com.dogo.klotinecommercemvvm.presentation.navigation.graph.client

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.navigation
import com.dogo.klotinecommercemvvm.presentation.navigation.Graph
import com.dogo.klotinecommercemvvm.presentation.navigation.screen.admin.AdminCategoryScreen
import com.dogo.klotinecommercemvvm.presentation.navigation.screen.client.ClientCategoryScreen
import com.dogo.klotinecommercemvvm.presentation.navigation.screen.client.ClientProductScreen
import com.dogo.klotinecommercemvvm.presentation.navigation.screen.client.ShoppingBagScreen
import com.dogo.klotinecommercemvvm.presentation.navigation.transition.WarmTransitions
import com.dogo.klotinecommercemvvm.presentation.screens.admin.Category.create.AdminCategoryCreateScreen
import com.dogo.klotinecommercemvvm.presentation.screens.admin.Category.update.AdminCategoryUpdateScreen
import com.dogo.klotinecommercemvvm.presentation.screens.admin.product.create.AdminProductCreateScreen
import com.dogo.klotinecommercemvvm.presentation.screens.admin.product.list.AdminProductListScreen
import com.dogo.klotinecommercemvvm.presentation.screens.admin.product.update.AdminProductUpdateScreen
import com.dogo.klotinecommercemvvm.presentation.screens.client.address.form.ClientAddressFormScreen
import com.dogo.klotinecommercemvvm.presentation.screens.client.address.form.ClientAddressFormViewModel
import com.dogo.klotinecommercemvvm.presentation.screens.client.address.list.ClientAddressListScreen
import com.dogo.klotinecommercemvvm.presentation.screens.client.detail.ClientProductDetailScreen
import com.dogo.klotinecommercemvvm.presentation.screens.client.product.listByCategory.ClientProductByCategoryListScreen
import com.dogo.klotinecommercemvvm.presentation.screens.client.shoppingBag.ClientShoppingBagScreen

fun NavGraphBuilder.ShoppingBagNavGraph(navController: NavHostController) {
    navigation(
        route = Graph.SHOPPING_BAG,
        startDestination = ShoppingBagScreen.shoppingBag.route
    ) {


        composable(
            route = ShoppingBagScreen.shoppingBag.route
        ) {
            ClientShoppingBagScreen(navController)

        }

        composable(
            route = ShoppingBagScreen.addressList.route,
            arguments = listOf(navArgument(ShoppingBagScreen.addressList.ARG_CHECKOUT) {
                type = NavType.BoolType
                defaultValue = true
            })
        ) { entry ->
            ClientAddressListScreen(
                navController,
                checkout = entry.arguments?.getBoolean(ShoppingBagScreen.addressList.ARG_CHECKOUT) ?: true
            )
        }

        composable(
            route = ShoppingBagScreen.addressCreate.route
        ) {
            ClientAddressFormScreen(navController)

        }

        composable(
            route = ShoppingBagScreen.addressUpdate.route,
            arguments = listOf(navArgument(ClientAddressFormViewModel.ADDRESS_ARG) {
                type = NavType.StringType
            })
        ) {
            ClientAddressFormScreen(navController)
        }



    }


}
