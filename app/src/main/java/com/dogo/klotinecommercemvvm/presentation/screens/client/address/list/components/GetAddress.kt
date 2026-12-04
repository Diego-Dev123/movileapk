package com.dogo.klotinecommercemvvm.presentation.screens.client.address.list.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import com.dogo.klotinecommercemvvm.domain.model.Address
import com.dogo.klotinecommercemvvm.domain.util.Resource
import com.dogo.klotinecommercemvvm.presentation.components.EmptyStateView
import com.dogo.klotinecommercemvvm.presentation.components.ErrorStateView
import com.dogo.klotinecommercemvvm.presentation.screens.client.address.list.ClientAddressListViewModel

@Composable
fun GetAddress(
    paddingValues: PaddingValues,
    vm: ClientAddressListViewModel,
    onEdit: (Address) -> Unit
) {
    when (val response = vm.addressReponse) {
        null, Resource.Loading -> AddressListSkeleton(paddingValues = paddingValues)
        is Resource.Success -> {
            if (response.data.isEmpty()) {
                EmptyStateView("Aún no tienes direcciones.", paddingValues = paddingValues)
            } else {
                ClientAddressListContent(
                    paddingValues = paddingValues,
                    addressList = response.data,
                    selectedId = vm.selectedId,
                    onSelect = vm::select,
                    onEdit = onEdit,
                    onDelete = vm::askDelete
                )
            }
        }
        is Resource.Failure -> ErrorStateView(
            message = response.message,
            onRetry = { vm.getSessionData() },
            paddingValues = paddingValues
        )
    }

    vm.deleteCandidate?.let { candidate ->
        DeleteAddressDialog(
            candidate = candidate,
            onConfirm = vm::confirmDelete,
            onCancel = vm::cancelDelete
        )
    }
}
