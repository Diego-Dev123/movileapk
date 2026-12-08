package com.dogo.klotinecommercemvvm.presentation.screens.client.address.list.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.dogo.klotinecommercemvvm.domain.model.Address
import com.dogo.klotinecommercemvvm.presentation.components.DeleteActionButton
import com.dogo.klotinecommercemvvm.presentation.components.EditActionButton
import com.dogo.klotinecommercemvvm.presentation.components.NeuSurface
import com.dogo.klotinecommercemvvm.presentation.components.Tone
import com.dogo.klotinecommercemvvm.presentation.components.ToneIcon
import com.dogo.klotinecommercemvvm.ui.theme.AppTheme
import com.dogo.klotinecommercemvvm.ui.theme.NeuDepth
import com.dogo.klotinecommercemvvm.ui.theme.Radius
import com.dogo.klotinecommercemvvm.ui.theme.Spacing

// dirección: tocarla la marca como destino; la elegida queda hundida con el check (sin cambiar el alto)
@Composable
fun ClientAddressListItem(
    modifier: Modifier = Modifier,
    address: Address,
    selected: Boolean,
    onSelect: (Address) -> Unit,
    onEdit: (Address) -> Unit,
    onDelete: (Address) -> Unit
) {
    val c = AppTheme.colors
    val details = listOfNotNull(address.neighborhood, address.municipality, address.department)
        .map { it.trim() }.filter { it.isNotEmpty() }.distinct().joinToString(", ")

    NeuSurface(
        modifier = modifier
            .padding(horizontal = Spacing.screenH, vertical = 7.dp)
            .fillMaxWidth()
            .semantics { this.selected = selected },
        shape = Radius.lg,
        depth = if (selected) NeuDepth.Inset(4.dp) else NeuDepth.Medium,
        onClick = { onSelect(address) },
        role = Role.RadioButton
    ) {
        Row(Modifier.fillMaxWidth().padding(AddressCardPadding), verticalAlignment = Alignment.CenterVertically) {
            ToneIcon(
                if (selected) Icons.Filled.CheckCircle else Icons.Outlined.LocationOn,
                if (selected) Tone.Brand else Tone.Neutral,
                size = AddressIconSize
            )
            Column(Modifier.weight(1f).padding(start = 12.dp, end = 8.dp)) {
                Text(address.address, style = MaterialTheme.typography.titleMedium,
                    color = if (selected) c.primary else c.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (details.isNotEmpty()) {
                    Text(details, style = MaterialTheme.typography.bodySmall, color = c.textSecondary, maxLines = 2, overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 2.dp))
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                EditActionButton(onClick = { onEdit(address) }, description = "Editar dirección")
                DeleteActionButton(onClick = { onDelete(address) }, description = "Eliminar dirección")
            }
        }
    }
}

// medidas compartidas con el skeleton para que la carga no cambie el alto de la lista
internal val AddressCardShape = RoundedCornerShape(24.dp)
internal val AddressCardPadding = 12.dp
internal val AddressIconSize = 48.dp
