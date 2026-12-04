package com.dogo.klotinecommercemvvm.presentation.screens.client.shoppingBag

import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.dogo.klotinecommercemvvm.presentation.components.DefaultTopBar
import com.dogo.klotinecommercemvvm.presentation.navigation.screen.client.ShoppingBagScreen
import com.dogo.klotinecommercemvvm.presentation.screens.client.shoppingBag.components.ClientShoppingBagBottomBar
import com.dogo.klotinecommercemvvm.presentation.screens.client.shoppingBag.components.ClientShoppingBagContent

@Composable
fun ClientShoppingBagScreen(navController: NavHostController, vm: ClientShoppingBagViewModel = hiltViewModel()){
    vm.getShoppingBag()
    Scaffold(
        topBar = {
            //con flecha para regresar y sin el ícono del carrito: ya estamos dentro de él
            DefaultTopBar(
                title = "Mi Carrito",
                upAvailable = true,
                navController = navController
            )
        },
        bottomBar = {
            ClientShoppingBagBottomBar(
                total = vm.totalPrice,
                onCheckout = {
                    navController.navigate(route = ShoppingBagScreen.addressList.route)
                }
            )
        }
    ) {paddingValues ->
        ClientShoppingBagContent(paddingValues = paddingValues, shoppingBag = vm.shoppingBag)
    }
}
