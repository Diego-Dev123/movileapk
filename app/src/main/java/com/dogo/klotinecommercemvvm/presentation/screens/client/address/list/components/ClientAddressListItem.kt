package com.dogo.klotinecommercemvvm.presentation.screens.client.address.list.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dogo.klotinecommercemvvm.domain.model.Address
import com.dogo.klotinecommercemvvm.presentation.components.DeleteActionButton
import com.dogo.klotinecommercemvvm.presentation.components.EditActionButton
import com.dogo.klotinecommercemvvm.ui.theme.Blue_800

// Tarjeta de dirección con el mismo lenguaje visual de productos y categorías (ItemCard): tarjeta blanca,
// esquinas de 16 dp, sombra de 5 dp, título en negrita y botones circulares de editar y eliminar.
// Tocar la tarjeta la marca como la dirección de entrega (borde y check, sin cambiar el alto de la tarjeta).
@Composable
fun ClientAddressListItem(
    modifier: Modifier = Modifier,
    address: Address,
    selected: Boolean,
    onSelect: (Address) -> Unit,
    onEdit: (Address) -> Unit,
    onDelete: (Address) -> Unit
) {
    // barrio, municipio y departamento en una línea; las direcciones antiguas solo tienen barrio
    val details = listOfNotNull(address.neighborhood, address.municipality, address.department)
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .distinct()
        .joinToString(", ")

    val borderColor by animateColorAsState(
        targetValue = if (selected) Blue_800 else Color.Transparent,
        label = "addressBorder"
    )

    Card(
        onClick = { onSelect(address) },
        modifier = modifier
            .padding(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 6.dp)
            .fillMaxWidth()
            .semantics { this.selected = selected },
        shape = AddressCardShape,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 5.dp),
        border = BorderStroke(1.5.dp, borderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AddressCardPadding),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(AddressIconSize)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Blue_800.copy(alpha = if (selected) 0.16f else 0.08f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    modifier = Modifier.size(24.dp),
                    imageVector = if (selected) Icons.Filled.CheckCircle else Icons.Outlined.LocationOn,
                    contentDescription = if (selected) "Dirección de entrega" else null,
                    tint = Blue_800
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp, end = 8.dp)
            ) {
                Text(
                    text = address.address,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp,
                    color = TitleColor,
                    letterSpacing = (-0.3).sp,
                    lineHeight = 22.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (details.isNotEmpty()) {
                    Text(
                        modifier = Modifier.padding(top = 2.dp),
                        text = details,
                        color = DescriptionColor,
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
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
internal val AddressCardShape = RoundedCornerShape(16.dp)
internal val AddressCardPadding = 12.dp
internal val AddressIconSize = 48.dp
private val TitleColor = Color(0xFF1A1A2E)
private val DescriptionColor = Color(0xFF6B7280)
