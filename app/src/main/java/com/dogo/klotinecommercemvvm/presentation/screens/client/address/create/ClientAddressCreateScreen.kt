package com.dogo.klotinecommercemvvm.presentation.screens.client.address.create

import com.dogo.klotinecommercemvvm.ui.theme.AppTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.dogo.klotinecommercemvvm.presentation.components.DefaultTopBar
import com.dogo.klotinecommercemvvm.presentation.screens.client.address.create.components.ClientAddressCreateContent
import com.dogo.klotinecommercemvvm.presentation.screens.client.address.create.components.CreateAddress

@Composable
fun ClientAddressCreateScreen(navController: NavHostController, vm: ClientAddressCreateViewModel = hiltViewModel()) {

    Scaffold(
        topBar = {
            DefaultTopBar(
                title = "Crear Direccion",
                upAvailable = true,
                navController = navController
            )
        },
        containerColor = AppTheme.colors.screen
    ) {paddingValues ->
        ClientAddressCreateContent(paddingValues)
    }

    CreateAddress()

}