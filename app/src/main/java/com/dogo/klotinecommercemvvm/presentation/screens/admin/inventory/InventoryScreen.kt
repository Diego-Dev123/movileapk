package com.dogo.klotinecommercemvvm.presentation.screens.admin.inventory

import com.dogo.klotinecommercemvvm.core.ImageVariant

import com.dogo.klotinecommercemvvm.ui.theme.Spacing
import com.dogo.klotinecommercemvvm.presentation.components.KeyValueRow
import com.dogo.klotinecommercemvvm.presentation.components.SectionHeader
import com.dogo.klotinecommercemvvm.presentation.components.NeuButton
import com.dogo.klotinecommercemvvm.presentation.components.ButtonSize
import com.dogo.klotinecommercemvvm.presentation.components.ButtonVariant
import com.dogo.klotinecommercemvvm.presentation.components.NeuTextField
import com.dogo.klotinecommercemvvm.presentation.components.NeuSheet
import com.dogo.klotinecommercemvvm.presentation.components.NeuChip
import com.dogo.klotinecommercemvvm.presentation.components.NeuSearchField
import com.dogo.klotinecommercemvvm.presentation.components.NeuTopBar
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.dogo.klotinecommercemvvm.domain.model.InventoryItem
import com.dogo.klotinecommercemvvm.domain.util.Resource
import com.dogo.klotinecommercemvvm.presentation.components.AppAsyncImage
import com.dogo.klotinecommercemvvm.presentation.components.AppIcons
import com.dogo.klotinecommercemvvm.presentation.components.DefaultTopBar
import com.dogo.klotinecommercemvvm.presentation.components.LocalAppMessenger
import com.dogo.klotinecommercemvvm.presentation.components.MessageType
import com.dogo.klotinecommercemvvm.presentation.components.NeuCard
import com.dogo.klotinecommercemvvm.presentation.components.NeuSegmented
import com.dogo.klotinecommercemvvm.presentation.components.ResourceView
import com.dogo.klotinecommercemvvm.presentation.screens.orders.components.formatOrderDate
import com.dogo.klotinecommercemvvm.ui.theme.AppTheme
import com.dogo.klotinecommercemvvm.ui.theme.Radius

@Composable
fun InventoryScreen(navController: NavHostController, vm: InventoryViewModel = hiltViewModel()) {
    val messenger = LocalAppMessenger.current
    LaunchedEffect(Unit) { vm.messages.collect { messenger.show(it, MessageType.Info) } }

    Scaffold(
        containerColor = AppTheme.colors.screen,
        topBar = { NeuTopBar(title = "Inventario", subtitle = "Existencias y movimientos", onBack = { navController.popBackStack() }) }
    ) { padding ->
        Column(Modifier.padding(padding)) {
            Row(
                Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                NeuSearchField(vm.query, { vm.query = it }, Modifier.weight(1f), placeholder = "Buscar producto")
                NeuChip("Stock bajo", vm.onlyLow, vm::toggleLow)
            }
            ResourceView(
                resource = vm.items,
                paddingValues = PaddingValues(),
                emptyMessage = if (vm.onlyLow) "Ningún producto con stock bajo" else "No hay productos",
                onRetry = { vm.load() },
                emptyIcon = AppIcons.Package
            ) { list ->
                val filtered = list.filter { vm.query.isBlank() || it.name.contains(vm.query.trim(), ignoreCase = true) }
                LazyColumn(
                    contentPadding = PaddingValues(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(filtered, key = { it.id }) { item -> InventoryRow(item) { vm.open(item) } }
                }
            }
        }
    }

    vm.editing?.let { AdjustDialog(it, vm) }
}

@Composable
private fun InventoryRow(item: InventoryItem, onClick: () -> Unit) {
    val colors = AppTheme.colors
    NeuCard(modifier = Modifier.fillMaxWidth(), onClick = onClick, contentPadding = PaddingValues(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AppAsyncImage(
                variant = ImageVariant.Small,
                modifier = Modifier
                    .size(52.dp)
                    .clip(Radius.sm),
                model = item.image,
                contentDescription = null
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(item.name, fontWeight = FontWeight.Bold, color = colors.textPrimary, maxLines = 1)
                Text(
                    if (item.tracked) "Bodega ${item.stock} · apartado ${item.reserved} · vendido ${item.sold}"
                    else "Sin control de inventario · vendido ${item.sold}",
                    fontSize = 12.sp,
                    color = colors.textSecondary
                )
            }
            val (label, color) = when {
                !item.tracked -> "—" to colors.textSecondary
                (item.available ?: 0) <= 0 -> "Agotado" to colors.danger
                item.low -> "${item.available}" to colors.warning
                else -> "${item.available}" to colors.success
            }
            Text(label, color = color, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
        }
    }
}

@Composable
private fun AdjustDialog(item: InventoryItem, vm: InventoryViewModel) {
    val colors = AppTheme.colors
    var type by remember { mutableStateOf("ENTRADA") }
    var quantity by remember { mutableStateOf("") }
    var reason by remember { mutableStateOf("") }
    var threshold by remember { mutableStateOf(item.lowStockThreshold.toString()) }
    val current = item.stock ?: 0
    val typed = quantity.toIntOrNull()

    NeuSheet(onDismiss = { vm.editing = null }, title = "Agregar stock") {
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
            // producto que se está editando, con su foto y lo que hay hoy
            Row(verticalAlignment = Alignment.CenterVertically) {
                AppAsyncImage(
                    variant = ImageVariant.Small,
                    modifier = Modifier
                        .size(64.dp)
                        .clip(Radius.sm),
                    model = item.image,
                    contentDescription = item.name
                )
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(item.name, fontWeight = FontWeight.Bold, color = colors.textPrimary, maxLines = 2)
                    Text(
                        if (item.tracked) "En bodega: $current · disponibles: ${item.available ?: 0}"
                        else "Aún sin control de inventario",
                        fontSize = 13.sp,
                        color = colors.textSecondary
                    )
                }
            }

            NeuSegmented(
                options = listOf("ENTRADA", "AJUSTE"),
                selected = type,
                label = { if (it == "ENTRADA") "Agregar unidades" else "Corregir conteo" },
                onSelect = { type = it },
                modifier = Modifier.fillMaxWidth()
            )
            NeuTextField(
                quantity, { quantity = it.filter(Char::isDigit).take(6) },
                label = if (type == "ENTRADA") "¿Cuántas unidades agregas?" else "Unidades contadas en bodega",
                keyboardType = KeyboardType.Number,
                supportingText = when {
                    type == "AJUSTE" -> "Reemplaza la existencia en bodega por este conteo"
                    typed != null && typed > 0 -> "Quedarán ${current + typed} unidades en bodega"
                    else -> "Se suman a las $current que ya tienes"
                }
            )
            if (type == "ENTRADA") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(1, 5, 10, 20).forEach { step ->
                        NeuButton(
                            "+$step",
                            { quantity = ((quantity.toIntOrNull() ?: 0) + step).coerceAtMost(999_999).toString() },
                            Modifier.weight(1f),
                            variant = ButtonVariant.Secondary,
                            size = ButtonSize.Small
                        )
                    }
                }
            }
            NeuTextField(reason, { reason = it.take(120) }, label = "Motivo (opcional)")
            NeuTextField(threshold, { threshold = it.filter(Char::isDigit).take(4) }, label = "Avisar stock bajo cuando queden", keyboardType = KeyboardType.Number)
            NeuButton(
                if (type == "ENTRADA") "Agregar al stock" else "Guardar conteo",
                { vm.adjust(type, typed, reason, threshold.toIntOrNull()) },
                Modifier.fillMaxWidth(),
                loading = vm.saving
            )

            SectionHeader("Movimientos recientes")
            val movements = (vm.movements as? Resource.Success)?.data.orEmpty()
            if (movements.isEmpty()) Text("Sin movimientos", style = MaterialTheme.typography.bodySmall, color = AppTheme.colors.textSecondary)
            movements.take(30).forEach { m ->
                KeyValueRow(
                    label = m.typeLabel + (m.orderId?.let { " · pedido #$it" } ?: "") + " · " + formatOrderDate(m.createdAt),
                    value = if (m.quantity > 0) "+${m.quantity}" else "${m.quantity}",
                    valueColor = if (m.quantity >= 0) AppTheme.colors.success else AppTheme.colors.danger
                )
            }
        }
    }
}
