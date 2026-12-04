package com.dogo.klotinecommercemvvm.presentation.screens.client.address.create.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.hilt.navigation.compose.hiltViewModel
import com.dogo.klotinecommercemvvm.domain.util.Resource
import com.dogo.klotinecommercemvvm.presentation.components.LocalAppMessenger
import com.dogo.klotinecommercemvvm.presentation.components.MessageType
import com.dogo.klotinecommercemvvm.presentation.components.ProgressBar
import com.dogo.klotinecommercemvvm.presentation.screens.admin.Category.create.AdminCategoryCreateViewModel
import com.dogo.klotinecommercemvvm.presentation.screens.client.address.create.ClientAddressCreateViewModel


@Composable
fun CreateAddress(vm: ClientAddressCreateViewModel = hiltViewModel()){
    val messenger = LocalAppMessenger.current
    when(val response = vm.addressResponse){
        Resource.Loading -> ProgressBar()
        is Resource.Success -> LaunchedEffect(response) {
            messenger.show("Direccion creada", MessageType.Success)
            vm.clearForm()
        }
        is Resource.Failure -> LaunchedEffect(response) {
            messenger.show(response.message, MessageType.Error)
        }
        else -> if (response != null) {
            LaunchedEffect(response) {
                messenger.show("Error desconocido", MessageType.Error)
            }
        }
    }
}
