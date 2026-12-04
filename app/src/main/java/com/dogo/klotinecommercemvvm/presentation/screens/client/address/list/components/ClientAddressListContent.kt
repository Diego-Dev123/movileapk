package com.dogo.klotinecommercemvvm.presentation.screens.client.address.list.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.dogo.klotinecommercemvvm.domain.model.Address

@Composable
fun ClientAddressListContent(
    paddingValues: PaddingValues,
    addressList: List<Address>,
    selectedId: String?,
    onSelect: (Address) -> Unit,
    onEdit: (Address) -> Unit,
    onDelete: (Address) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues),
        // mismo margen superior que el skeleton; abajo deja libre el botón flotante de agregar
        contentPadding = PaddingValues(top = 8.dp, bottom = 104.dp)
    ) {
        items(
            items = addressList,
            key = { address -> address.id ?: address.address }
        ) { address ->
            ClientAddressListItem(
                modifier = Modifier.animateItem(),
                address = address,
                selected = address.id != null && address.id == selectedId,
                onSelect = onSelect,
                onEdit = onEdit,
                onDelete = onDelete
            )
        }
    }
}
