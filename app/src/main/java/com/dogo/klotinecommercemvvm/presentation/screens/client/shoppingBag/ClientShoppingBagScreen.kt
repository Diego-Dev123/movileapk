package com.dogo.klotinecommercemvvm.presentation.screens.client.shoppingBag

import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.dogo.klotinecommercemvvm.presentation.components.DefaultTopBar
import com.dogo.klotinecommercemvvm.presentation.components.EmptyStateView
import com.dogo.klotinecommercemvvm.presentation.components.LocalAppMessenger
import com.dogo.klotinecommercemvvm.presentation.components.MessageType
import com.dogo.klotinecommercemvvm.presentation.components.SkeletonDetail
import com.dogo.klotinecommercemvvm.presentation.navigation.screen.client.ShoppingBagScreen
import com.dogo.klotinecommercemvvm.presentation.screens.client.shoppingBag.components.ClientShoppingBagBottomBar
import com.dogo.klotinecommercemvvm.presentation.screens.client.shoppingBag.components.ClientShoppingBagContent
import com.dogo.klotinecommercemvvm.ui.theme.AppTheme

@Composable
fun ClientShoppingBagScreen(navController: NavHostController, vm: ClientShoppingBagViewModel = hiltViewModel()){
    val messenger = LocalAppMessenger.current
    // el formulario de dirección se abre desde aquí: el mapa queda listo de antemano
    com.dogo.klotinecommercemvvm.presentation.screens.client.address.form.components.map.PrewarmAddressMap()
    LaunchedEffect(Unit) { vm.messages.collect { messenger.show(it, MessageType.Error) } }
    Scaffold(
        containerColor = AppTheme.colors.screen,
        topBar = {
            //con flecha para regresar y sin el ícono del carrito: ya estamos dentro de él
            DefaultTopBar(
                title = "Mi carrito",
                upAvailable = true,
                navController = navController
            )
        },
        bottomBar = {
            if (vm.shoppingBag.isNotEmpty()) {
                ClientShoppingBagBottomBar(
                    total = vm.totalPrice,
                    onCheckout = {
                        navController.navigate(route = ShoppingBagScreen.addressList.checkout())
                    }
                )
            }
        }
    ) {paddingValues ->
        when {
            vm.loading -> SkeletonDetail(paddingValues = paddingValues)
            vm.shoppingBag.isEmpty() -> EmptyStateView(
                title = "Tu carrito está vacío",
                message = "Agrega productos desde el catálogo. Tu carrito se guarda en tu cuenta.",
                paddingValues = paddingValues
            )
            else -> ClientShoppingBagContent(paddingValues = paddingValues, shoppingBag = vm.shoppingBag, vm = vm)
        }
    }
}
