package com.dogo.klotinecommercemvvm.presentation.screens.admin.coupons

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.dogo.klotinecommercemvvm.domain.model.Coupon
import com.dogo.klotinecommercemvvm.presentation.components.AppIcons
import com.dogo.klotinecommercemvvm.presentation.components.ButtonVariant
import com.dogo.klotinecommercemvvm.presentation.components.LocalAppMessenger
import com.dogo.klotinecommercemvvm.presentation.components.MessageType
import com.dogo.klotinecommercemvvm.presentation.components.NeuButton
import com.dogo.klotinecommercemvvm.presentation.components.NeuCard
import com.dogo.klotinecommercemvvm.presentation.components.NeuChip
import com.dogo.klotinecommercemvvm.presentation.components.NeuDateTimeField
import com.dogo.klotinecommercemvvm.presentation.components.NeuDialog
import com.dogo.klotinecommercemvvm.presentation.components.NeuFab
import com.dogo.klotinecommercemvvm.presentation.components.NeuSegmented
import com.dogo.klotinecommercemvvm.presentation.components.NeuSheet
import com.dogo.klotinecommercemvvm.presentation.components.NeuSwitch
import com.dogo.klotinecommercemvvm.presentation.components.NeuTextField
import com.dogo.klotinecommercemvvm.presentation.components.NeuTopBar
import com.dogo.klotinecommercemvvm.presentation.components.ResourceView
import com.dogo.klotinecommercemvvm.presentation.components.StatusBadge
import com.dogo.klotinecommercemvvm.presentation.components.Tone
import com.dogo.klotinecommercemvvm.presentation.components.enterStagger
import com.dogo.klotinecommercemvvm.presentation.util.formatPrice
import com.dogo.klotinecommercemvvm.presentation.util.parseServerDate
import com.dogo.klotinecommercemvvm.presentation.util.toServerDate
import com.dogo.klotinecommercemvvm.ui.theme.AppTheme
import com.dogo.klotinecommercemvvm.ui.theme.Spacing

@Composable
fun CouponsScreen(navController: NavHostController, vm: CouponsViewModel = hiltViewModel()) {
    val messenger = LocalAppMessenger.current
    LaunchedEffect(Unit) { vm.messages.collect { (text, error) -> messenger.show(text, if (error) MessageType.Error else MessageType.Success) } }

    Scaffold(
        containerColor = AppTheme.colors.screen,
        topBar = { NeuTopBar(title = "Cupones", subtitle = "Descuentos para tus clientes", onBack = { navController.popBackStack() }) },
        floatingActionButton = { NeuFab(Icons.Default.Add, "Nuevo cupón", { vm.editing = Coupon() }) }
    ) { padding ->
        ResourceView(vm.coupons, padding, "Aún no tienes cupones", { vm.load() }, AppIcons.Ticket) { list ->
            LazyColumn(
                Modifier.padding(padding),
                contentPadding = PaddingValues(start = Spacing.screenH, end = Spacing.screenH, top = Spacing.md, bottom = 100.dp),
                verticalArrangement = Arrangement.spacedBy(Spacing.md)
            ) {
                itemsIndexed(list, key = { _, c -> c.id ?: 0 }) { i, c ->
                    CouponRow(c, Modifier.enterStagger(i), onClick = { vm.editing = c }, onToggle = { vm.toggleActive(c) })
                }
            }
        }
    }
    vm.editing?.let { CouponForm(it, vm) }
}

fun Coupon.valueLabel() = if (isPercent) "${value.toInt()} %" else formatPrice(value)

@Composable
private fun CouponRow(c: Coupon, modifier: Modifier, onClick: () -> Unit, onToggle: () -> Unit) {
    val colors = AppTheme.colors
    NeuCard(modifier.fillMaxWidth(), onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    Text(c.code, style = MaterialTheme.typography.titleMedium, color = colors.primary)
                    StatusBadge(c.valueLabel(), Tone.Accent)
                }
                Text(
                    listOfNotNull(
                        "Usado ${c.uses}" + (c.maxUses?.let { " de $it" } ?: ""),
                        c.minPurchase?.let { "mín. ${formatPrice(it)}" },
                        c.expiresAt?.let { "vence ${it.take(10)}" }
                    ).joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall, color = colors.textSecondary
                )
            }
            NeuSwitch(checked = c.active, onCheckedChange = { onToggle() }, contentDescription = if (c.active) "Desactivar cupón" else "Activar cupón")
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CouponForm(initial: Coupon, vm: CouponsViewModel) {
    fun num(v: Double?) = v?.let { if (it % 1.0 == 0.0) it.toLong().toString() else it.toString() } ?: ""
    var code by remember { mutableStateOf(initial.code) }
    var description by remember { mutableStateOf(initial.description ?: "") }
    var type by remember { mutableStateOf(initial.type) }
    var value by remember { mutableStateOf(num(initial.value.takeIf { it > 0 })) }
    var maxDiscount by remember { mutableStateOf(num(initial.maxDiscount)) }
    var minPurchase by remember { mutableStateOf(num(initial.minPurchase)) }
    var maxUses by remember { mutableStateOf(initial.maxUses?.toString() ?: "") }
    var perUser by remember { mutableStateOf(initial.maxUsesPerUser?.toString() ?: "") }
    var expires by remember { mutableStateOf(parseServerDate(initial.expiresAt)) }
    var categoryIds by remember { mutableStateOf(initial.categoryIds.toSet()) }
    var confirmDelete by remember { mutableStateOf(false) }

    val percentError = if (type == "PERCENT" && (value.toIntOrNull() ?: 0) > 100) "Máximo 100 %" else null
    val codeError = if (code.isNotEmpty() && code.length < 3) "Mínimo 3 caracteres" else null
    val valid = code.length >= 3 && value.isNotBlank() && (value.toDoubleOrNull() ?: 0.0) > 0 && percentError == null

    NeuSheet(onDismiss = { vm.editing = null }, title = if (initial.id == null) "Nuevo cupón" else "Editar cupón") {
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
            NeuTextField(code, { code = it.uppercase().filter { c -> c.isLetterOrDigit() || c == '-' || c == '_' }.take(30) },
                label = "Código", leadingIcon = AppIcons.Ticket, errorText = codeError, capitalization = KeyboardCapitalization.Characters)
            NeuTextField(description, { description = it.take(120) }, label = "Descripción (opcional)")
            NeuSegmented(listOf("PERCENT", "FIXED"), type, { if (it == "PERCENT") "Porcentaje" else "Valor fijo" }, { type = it }, Modifier.fillMaxWidth())
            NeuTextField(value, { value = it.filter(Char::isDigit).take(9) },
                label = if (type == "PERCENT") "Porcentaje (1-100)" else "Valor en pesos", keyboardType = KeyboardType.Number, errorText = percentError,
                money = type != "PERCENT")
            if (type == "PERCENT") NeuTextField(maxDiscount, { maxDiscount = it.filter(Char::isDigit).take(9) },
                label = "Tope del descuento (opcional)", keyboardType = KeyboardType.Number, money = true)
            NeuTextField(minPurchase, { minPurchase = it.filter(Char::isDigit).take(9) },
                label = "Compra mínima (opcional)", keyboardType = KeyboardType.Number, money = true)
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                NeuTextField(maxUses, { maxUses = it.filter(Char::isDigit).take(6) }, Modifier.weight(1f),
                    label = "Usos totales", keyboardType = KeyboardType.Number)
                NeuTextField(perUser, { perUser = it.filter(Char::isDigit).take(4) }, Modifier.weight(1f),
                    label = "Por cliente", keyboardType = KeyboardType.Number)
            }
            NeuDateTimeField("Vencimiento (opcional)", expires, { expires = it })
            if (vm.categories.isNotEmpty()) {
                Text("Solo para categorías (ninguna = toda la tienda)", style = MaterialTheme.typography.labelMedium, color = AppTheme.colors.textSecondary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(Spacing.sm), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    vm.categories.forEach { cat ->
                        val id = cat.id?.toLongOrNull() ?: return@forEach
                        NeuChip(cat.name, id in categoryIds, {
                            categoryIds = if (id in categoryIds) categoryIds - id else categoryIds + id
                        })
                    }
                }
            }
            NeuButton(
                "Guardar cupón",
                onClick = {
                    vm.save(initial.copy(
                        code = code, description = description.ifBlank { null }, type = type,
                        value = value.toDoubleOrNull() ?: 0.0,
                        maxDiscount = maxDiscount.toDoubleOrNull().takeIf { type == "PERCENT" },
                        minPurchase = minPurchase.toDoubleOrNull(),
                        maxUses = maxUses.toIntOrNull(), maxUsesPerUser = perUser.toIntOrNull(),
                        expiresAt = expires?.let { toServerDate(it) },
                        categoryIds = categoryIds.toList()
                    ))
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = valid,
                loading = vm.saving
            )
            if (initial.id != null) {
                NeuButton("Eliminar cupón", { confirmDelete = true }, Modifier.fillMaxWidth(),
                    variant = ButtonVariant.Danger, icon = Icons.Outlined.Delete)
            }
        }
    }

    if (confirmDelete) {
        NeuDialog(
            onDismiss = { confirmDelete = false },
            title = "Eliminar cupón",
            message = "El cupón ${initial.code} dejará de funcionar. Los pedidos que ya lo usaron no cambian.",
            icon = Icons.Outlined.Delete,
            tone = Tone.Danger,
            confirmText = "Eliminar",
            destructive = true,
            onConfirm = {
                confirmDelete = false
                vm.delete(initial)
            }
        )
    }
}
