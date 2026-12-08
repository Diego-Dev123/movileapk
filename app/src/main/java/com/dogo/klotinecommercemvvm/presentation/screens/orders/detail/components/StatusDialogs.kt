package com.dogo.klotinecommercemvvm.presentation.screens.orders.detail.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.dogo.klotinecommercemvvm.presentation.components.AppIcons
import com.dogo.klotinecommercemvvm.presentation.components.ButtonSize
import com.dogo.klotinecommercemvvm.presentation.components.ButtonVariant
import com.dogo.klotinecommercemvvm.presentation.components.NeuButton
import com.dogo.klotinecommercemvvm.presentation.components.NeuChip
import com.dogo.klotinecommercemvvm.presentation.components.NeuDialog
import com.dogo.klotinecommercemvvm.presentation.components.NeuTextField
import com.dogo.klotinecommercemvvm.presentation.components.Tone
import com.dogo.klotinecommercemvvm.presentation.screens.orders.components.Carriers
import com.dogo.klotinecommercemvvm.presentation.screens.orders.components.parsePickupPayload
import com.dogo.klotinecommercemvvm.presentation.screens.orders.components.pickupScanOptions
import com.dogo.klotinecommercemvvm.presentation.util.formatPrice
import com.dogo.klotinecommercemvvm.ui.theme.AppTheme
import com.journeyapps.barcodescanner.ScanContract

// admin: transportadora + número de guía antes de pasar a "en camino"
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ShipDialog(
    working: Boolean,
    onConfirm: (carrier: String, trackingNumber: String) -> Unit,
    onDismiss: () -> Unit
) {
    var selected by rememberSaveable { mutableStateOf(Carriers.names.first()) }
    var otherCarrier by rememberSaveable { mutableStateOf("") }
    var guide by rememberSaveable { mutableStateOf("") }

    val carrier = if (selected == Carriers.OTHER) otherCarrier.trim() else selected
    val valid = carrier.isNotEmpty() && guide.trim().isNotEmpty()

    NeuDialog(
        onDismiss = onDismiss,
        title = "Enviar pedido",
        message = "¿Con qué transportadora lo enviaste?",
        icon = AppIcons.Shipping,
        confirmText = "Marcar en camino",
        onConfirm = { onConfirm(carrier, guide) },
        loading = working,
        confirmEnabled = valid
    ) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Carriers.names.forEach { name ->
                NeuChip(text = name, selected = selected == name, onClick = { selected = name })
            }
        }
        if (selected == Carriers.OTHER) {
            NeuTextField(
                value = otherCarrier,
                onValueChange = { otherCarrier = it },
                label = "Transportadora",
                capitalization = KeyboardCapitalization.Words,
                maxLength = 100
            )
        }
        NeuTextField(
            value = guide,
            onValueChange = { guide = it },
            label = "Número de guía",
            capitalization = KeyboardCapitalization.Characters,
            maxLength = 100
        )
        Text("El cliente recibirá una notificación con la guía.", style = MaterialTheme.typography.bodySmall, color = AppTheme.colors.textSecondary)
    }
}

@Composable
fun DeliverDialog(working: Boolean, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    NeuDialog(
        onDismiss = onDismiss,
        title = "¿Pedido entregado?",
        message = "Confírmalo cuando la transportadora lo haya entregado. El cliente recibirá una notificación.",
        icon = Icons.Default.Check,
        tone = Tone.Success,
        confirmText = "Sí, entregado",
        onConfirm = onConfirm,
        loading = working
    )
}

@Composable
fun ReadyDialog(working: Boolean, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    NeuDialog(
        onDismiss = onDismiss,
        title = "¿Listo para recoger?",
        message = "El cliente recibirá una notificación para pasar por el punto de recogida con su código.",
        icon = AppIcons.Store,
        confirmText = "Avisar al cliente",
        onConfirm = onConfirm,
        loading = working
    )
}

// admin: código de 6 caracteres o QR del cliente
@Composable
fun PickupConfirmDialog(orderId: Long, working: Boolean, onConfirm: (String) -> Unit, onDismiss: () -> Unit) {
    var code by rememberSaveable { mutableStateOf("") }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    val scanner = rememberLauncherForActivityResult(ScanContract()) { result ->
        val parsed = parsePickupPayload(result.contents) ?: run {
            if (result.contents != null) error = "Ese QR no es de un pedido Dievapp"
            return@rememberLauncherForActivityResult
        }
        if (parsed.first != orderId) {
            error = "El QR es del pedido #${parsed.first}, no de este"
        } else {
            code = parsed.second
            error = null
            onConfirm(parsed.second)
        }
    }
    NeuDialog(
        onDismiss = onDismiss,
        title = "Entregar pedido #$orderId",
        message = "Escanea el QR del cliente o escribe el código que aparece en su app.",
        icon = AppIcons.QrCode,
        confirmText = "Confirmar entrega",
        onConfirm = { onConfirm(code) },
        loading = working,
        confirmEnabled = code.trim().length >= 6
    ) {
        NeuButton(
            "Escanear QR",
            onClick = { scanner.launch(pickupScanOptions()) },
            modifier = Modifier.fillMaxWidth(),
            variant = ButtonVariant.Secondary,
            size = ButtonSize.Medium,
            icon = AppIcons.Camera,
            enabled = !working
        )
        NeuTextField(
            value = code,
            onValueChange = { code = it.uppercase().filter { ch -> ch.isLetterOrDigit() }; error = null },
            label = "Código de recogida",
            capitalization = KeyboardCapitalization.Characters,
            errorText = error,
            maxLength = 12,
            onDone = { if (code.length >= 6) onConfirm(code) }
        )
    }
}

// admin: reembolso manual por Mercado Pago (total o parcial)
@Composable
fun RefundDialog(maxAmount: Double, working: Boolean, onConfirm: (Double, String) -> Unit, onDismiss: () -> Unit) {
    var amountText by rememberSaveable { mutableStateOf(maxAmount.toLong().toString()) }
    var reason by rememberSaveable { mutableStateOf("") }
    val amount = amountText.toDoubleOrNull()
    val amountError = when {
        amountText.isBlank() -> null
        amount == null || amount <= 0 -> "Monto no válido"
        amount > maxAmount + 0.01 -> "Máximo ${formatPrice(maxAmount)}"
        else -> null
    }
    val valid = amount != null && amountError == null && reason.trim().length >= 3
    NeuDialog(
        onDismiss = onDismiss,
        title = "Reembolsar",
        message = "Se devuelve por Mercado Pago al medio de pago del cliente. Esta acción no se puede deshacer.",
        icon = AppIcons.Money,
        tone = Tone.Danger,
        confirmText = "Reembolsar",
        onConfirm = { amount?.let { onConfirm(it, reason) } },
        destructive = true,
        loading = working,
        confirmEnabled = valid
    ) {
        NeuTextField(
            value = amountText,
            onValueChange = { amountText = it.filter { ch -> ch.isDigit() } },
            label = "Monto (máx. ${formatPrice(maxAmount)})",
            keyboardType = KeyboardType.Number,
            money = true,
            errorText = amountError,
            maxLength = 12
        )
        NeuTextField(
            value = reason,
            onValueChange = { reason = it },
            label = "Motivo",
            placeholder = "Ej.: producto sin stock, cobro duplicado…",
            capitalization = KeyboardCapitalization.Sentences,
            maxLength = 250
        )
    }
}
