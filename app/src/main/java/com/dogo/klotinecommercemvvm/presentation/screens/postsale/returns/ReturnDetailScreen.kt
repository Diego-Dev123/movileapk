package com.dogo.klotinecommercemvvm.presentation.screens.postsale.returns

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.dogo.klotinecommercemvvm.domain.model.ReturnReason
import com.dogo.klotinecommercemvvm.domain.model.ReturnRequest
import com.dogo.klotinecommercemvvm.domain.model.ReturnStatus
import com.dogo.klotinecommercemvvm.domain.util.Resource
import com.dogo.klotinecommercemvvm.presentation.components.AppAsyncImage
import com.dogo.klotinecommercemvvm.presentation.components.AppIcons
import com.dogo.klotinecommercemvvm.presentation.components.ButtonSize
import com.dogo.klotinecommercemvvm.presentation.components.ButtonVariant
import com.dogo.klotinecommercemvvm.presentation.components.DefaultTopBar
import com.dogo.klotinecommercemvvm.presentation.components.ErrorStateView
import com.dogo.klotinecommercemvvm.presentation.components.KeyValueRow
import com.dogo.klotinecommercemvvm.presentation.components.LocalAppMessenger
import com.dogo.klotinecommercemvvm.presentation.components.MessageType
import com.dogo.klotinecommercemvvm.presentation.components.NeuButton
import com.dogo.klotinecommercemvvm.presentation.components.NeuDialog
import com.dogo.klotinecommercemvvm.presentation.components.NeuSection
import com.dogo.klotinecommercemvvm.presentation.components.NeuSheet
import com.dogo.klotinecommercemvvm.presentation.components.NeuSwitch
import com.dogo.klotinecommercemvvm.presentation.components.NeuTextAction
import com.dogo.klotinecommercemvvm.presentation.components.NeuTextField
import com.dogo.klotinecommercemvvm.presentation.components.SkeletonDetail
import com.dogo.klotinecommercemvvm.presentation.components.StatusBadge
import com.dogo.klotinecommercemvvm.presentation.components.Tone
import com.dogo.klotinecommercemvvm.presentation.navigation.screen.orders.OrdersScreen
import com.dogo.klotinecommercemvvm.presentation.navigation.screen.postsale.PostSaleScreen
import com.dogo.klotinecommercemvvm.presentation.screens.orders.components.formatOrderDate
import com.dogo.klotinecommercemvvm.presentation.util.formatPrice
import com.dogo.klotinecommercemvvm.ui.theme.AppTheme
import com.dogo.klotinecommercemvvm.ui.theme.NeuDepth
import com.dogo.klotinecommercemvvm.ui.theme.Radius
import com.dogo.klotinecommercemvvm.ui.theme.Spacing
import com.dogo.klotinecommercemvvm.ui.theme.neumorphic

@Composable
fun ReturnDetailScreen(navController: NavHostController, admin: Boolean, vm: ReturnDetailViewModel = hiltViewModel()) {
    val messenger = LocalAppMessenger.current
    LaunchedEffect(Unit) {
        vm.events.collect { e -> if (e is ReturnEvent.Message) messenger.show(e.text, if (e.error) MessageType.Error else MessageType.Success) }
    }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia(MAX_EVIDENCES)) { if (it.isNotEmpty()) vm.addEvidence(it) }
    val c = AppTheme.colors
    val r = (vm.detail as? Resource.Success)?.data
    val open = r != null && (r.returnStatus == ReturnStatus.SOLICITADA || r.returnStatus == ReturnStatus.REEMBOLSO_FALLIDO)

    Scaffold(
        containerColor = c.screen,
        topBar = { DefaultTopBar("Devolución #${vm.returnId}", upAvailable = true, navController = navController) },
        bottomBar = {
            if (admin && open) {
                Row(
                    Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = Spacing.screenH, vertical = Spacing.md),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.md)
                ) {
                    NeuButton("Rechazar", { vm.showReject = true }, Modifier.weight(1f), variant = ButtonVariant.Secondary,
                        icon = Icons.Default.Close, enabled = !vm.working)
                    NeuButton(if (r?.returnStatus == ReturnStatus.REEMBOLSO_FALLIDO) "Reintentar" else "Aprobar",
                        { vm.showApprove = true }, Modifier.weight(1f), icon = Icons.Default.Check, enabled = !vm.working)
                }
            }
        }
    ) { padding ->
        when (val d = vm.detail) {
            null, Resource.Loading -> SkeletonDetail(paddingValues = padding)
            is Resource.Failure -> ErrorStateView(d.message, onRetry = { vm.load() }, paddingValues = padding)
            is Resource.Success -> DetailContent(Modifier.padding(padding), d.data, admin, vm, navController) {
                picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            }
        }
    }

    if (r != null && vm.showApprove) ApproveSheet(r, vm)
    if (vm.showReject) RejectDialog(vm)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DetailContent(
    modifier: Modifier,
    r: ReturnRequest,
    admin: Boolean,
    vm: ReturnDetailViewModel,
    navController: NavHostController,
    onAddPhotos: () -> Unit
) {
    val c = AppTheme.colors
    Column(
        modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = Spacing.screenH, vertical = Spacing.md),
        verticalArrangement = Arrangement.spacedBy(Spacing.lg)
    ) {
        NeuSection(title = null) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Devolución #${r.id}", style = MaterialTheme.typography.titleLarge, color = c.textPrimary)
                    Text("Solicitada ${formatOrderDate(r.createdAt)}", style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                }
                ReturnStatusBadge(r.returnStatus)
            }
            if (r.testMode) StatusBadge("Pago de prueba: el reembolso es simulado por Mercado Pago", Tone.Warning)
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.lg)) {
                NeuTextAction("Ver pedido #${r.orderId}", { navController.navigate(OrdersScreen.detail.pass(r.orderId, admin)) })
                if (!admin) NeuTextAction("Escribir a soporte", { navController.navigate(PostSaleScreen.support(order = r.orderId)) })
            }
            if (admin && r.userName != null) KeyValueRow("Cliente", r.userName)
        }

        NeuSection("Motivo", icon = AppIcons.Tune) {
            Text(r.returnReason.label, style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
            r.description?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = c.textSecondary) }
        }

        NeuSection("Productos", icon = AppIcons.Package) {
            r.items.orEmpty().forEach { item ->
                ReturnItemRow(item) { Text("×${item.quantity}", style = MaterialTheme.typography.titleSmall, color = c.textPrimary) }
            }
        }

        NeuSection("Reembolso", icon = AppIcons.Money) {
            r.requestedAmount?.let { KeyValueRow("Solicitado", formatPrice(it)) }
            if (admin) r.maxRefundable?.let { KeyValueRow("Máximo reembolsable", formatPrice(it)) }
            r.refundAmount?.let { KeyValueRow("Reembolsado", formatPrice(it), emphasize = true, valueColor = c.success) }
            if (r.returnStatus == ReturnStatus.APROBADA) KeyValueRow("Volvió al inventario", if (r.restock) "Sí" else "No")
            r.resolvedAt?.let { KeyValueRow("Resuelta", formatOrderDate(it)) }
            r.adminNote?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = c.textSecondary,
                    modifier = Modifier.fillMaxWidth().neumorphic(c, Radius.sm, NeuDepth.Inset(2.dp)).padding(Spacing.md))
            }
        }

        NeuSection("Evidencias", icon = AppIcons.Photo) {
            val evidences = r.evidences.orEmpty()
            if (evidences.isEmpty()) Text("Sin fotos adjuntas.", style = MaterialTheme.typography.bodySmall, color = c.textTertiary)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(Spacing.sm), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                evidences.forEach { url ->
                    Box(Modifier.size(96.dp).neumorphic(c, Radius.sm, NeuDepth.Inset(2.dp)).padding(3.dp)) {
                        AppAsyncImage(url, "Evidencia", Modifier.fillMaxSize().clip(RoundedCornerShape(10.dp)), contentScale = ContentScale.Crop)
                    }
                }
            }
            if (!admin && r.returnStatus == ReturnStatus.SOLICITADA && evidences.size < 6) {
                NeuButton("Agregar fotos", onAddPhotos, variant = ButtonVariant.Secondary, size = ButtonSize.Small,
                    icon = AppIcons.Photo, loading = vm.working)
            }
        }
        Spacer(Modifier.height(Spacing.sm))
    }
}

@Composable
private fun ApproveSheet(r: ReturnRequest, vm: ReturnDetailViewModel) {
    val c = AppTheme.colors
    val max = r.maxRefundable ?: r.requestedAmount ?: 0.0
    var amountText by rememberSaveable { mutableStateOf(((r.requestedAmount ?: max).coerceAtMost(max)).toLong().toString()) }
    // un producto defectuoso no vuelve a la venta por defecto
    var restock by rememberSaveable { mutableStateOf(r.returnReason != ReturnReason.DEFECTUOSO) }
    var note by rememberSaveable { mutableStateOf("") }
    val amount = amountText.toDoubleOrNull()
    val error = when {
        amountText.isBlank() || amount == null || amount <= 0 -> "Monto no válido"
        amount > max + 0.01 -> "Máximo ${formatPrice(max)}"
        else -> null
    }
    NeuSheet(onDismiss = { if (!vm.working) vm.showApprove = false }, title = "Aprobar y reembolsar") {
        Text("El reembolso se envía por Mercado Pago al medio de pago del cliente.", style = MaterialTheme.typography.bodyMedium, color = c.textSecondary)
        NeuTextField(
            value = amountText,
            onValueChange = { amountText = it.filter(Char::isDigit) },
            label = "Monto a reembolsar (máx. ${formatPrice(max)})",
            keyboardType = KeyboardType.Number,
            money = true,
            errorText = error,
            maxLength = 12
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Devolver al inventario", style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
                Text("Suma las unidades de nuevo al stock disponible", style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
            }
            NeuSwitch(restock, { restock = it }, contentDescription = "Devolver al inventario")
        }
        NeuTextField(
            value = note,
            onValueChange = { note = it },
            label = "Nota para el cliente (opcional)",
            singleLine = false,
            minLines = 2,
            maxLength = 1000,
            capitalization = KeyboardCapitalization.Sentences
        )
        NeuButton(
            "Aprobar y reembolsar",
            { amount?.let { vm.approve(it, restock, note) } },
            Modifier.fillMaxWidth(),
            size = ButtonSize.Large,
            enabled = error == null,
            loading = vm.working,
            icon = Icons.Default.Check
        )
    }
}

@Composable
private fun RejectDialog(vm: ReturnDetailViewModel) {
    var note by rememberSaveable { mutableStateOf("") }
    NeuDialog(
        onDismiss = { if (!vm.working) vm.showReject = false },
        title = "Rechazar devolución",
        message = "El cliente verá este motivo en la app y en el chat de soporte.",
        icon = Icons.Default.Close,
        tone = Tone.Danger,
        confirmText = "Rechazar",
        onConfirm = { vm.reject(note) },
        destructive = true,
        loading = vm.working,
        confirmEnabled = note.trim().length >= 5
    ) {
        NeuTextField(
            value = note,
            onValueChange = { note = it },
            label = "Motivo del rechazo",
            singleLine = false,
            minLines = 3,
            maxLength = 1000,
            capitalization = KeyboardCapitalization.Sentences
        )
    }
}
