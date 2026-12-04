package com.dogo.klotinecommercemvvm.presentation.screens.client.address.list

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.dogo.klotinecommercemvvm.presentation.components.DefaultTopBar
import com.dogo.klotinecommercemvvm.presentation.components.LocalAppMessenger
import com.dogo.klotinecommercemvvm.presentation.components.MessageType
import com.dogo.klotinecommercemvvm.presentation.navigation.Graph
import com.dogo.klotinecommercemvvm.presentation.navigation.screen.client.ShoppingBagScreen
import com.dogo.klotinecommercemvvm.presentation.screens.client.address.form.ADDRESS_SAVED_KEY
import com.dogo.klotinecommercemvvm.presentation.screens.client.address.list.components.GetAddress
import com.dogo.klotinecommercemvvm.ui.theme.Blue_800

@Composable
fun ClientAddressListScreen(navController: NavHostController, vm: ClientAddressListViewModel = hiltViewModel()) {

    val messenger = LocalAppMessenger.current
    LaunchedEffect(Unit) {
        vm.events.collect { event ->
            when (event) {
                is AddressListEvent.Deleted -> messenger.show(event.message, MessageType.Success)
                is AddressListEvent.Error -> messenger.show(event.message, MessageType.Error)
            }
        }
    }

    // al volver de crear o editar una dirección se recarga la lista
    val savedStateHandle = remember { navController.currentBackStackEntry?.savedStateHandle }
    LaunchedEffect(savedStateHandle) {
        val handle = savedStateHandle ?: return@LaunchedEffect
        handle.getStateFlow(ADDRESS_SAVED_KEY, false).collect { saved ->
            if (saved) {
                handle[ADDRESS_SAVED_KEY] = false
                vm.getSessionData()
            }
        }
    }

    Scaffold(
        topBar = {
            DefaultTopBar(
                title = "Direcciones",
                upAvailable = true,
                navController = navController
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                modifier = Modifier.padding(bottom = 30.dp),
                containerColor = Blue_800,
                contentColor = Color.White,
                onClick = {
                    navController.navigate(route = ShoppingBagScreen.addressCreate.route)
                }
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Agregar dirección"
                )
            }
        }
    ) {paddingValues ->
        GetAddress(
            paddingValues = paddingValues,
            vm = vm,
            onEdit = { address ->
                navController.navigate(route = ShoppingBagScreen.addressUpdate.passAddress(address.toJson()))
            }
        )
    }
}