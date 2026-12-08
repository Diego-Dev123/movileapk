package com.dogo.klotinecommercemvvm.presentation.screens.orders.detail

import com.dogo.klotinecommercemvvm.core.ImageVariant

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.dogo.klotinecommercemvvm.domain.model.Order
import com.dogo.klotinecommercemvvm.domain.model.OrderStatus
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
import com.dogo.klotinecommercemvvm.presentation.components.NeuDivider
import com.dogo.klotinecommercemvvm.presentation.components.NeuIconButton
import com.dogo.klotinecommercemvvm.presentation.components.NeuSection
import com.dogo.klotinecommercemvvm.presentation.components.NeuWell
import com.dogo.klotinecommercemvvm.presentation.components.SkeletonDetail
import com.dogo.klotinecommercemvvm.presentation.components.StatusBadge
import com.dogo.klotinecommercemvvm.presentation.components.Tone
import com.dogo.klotinecommercemvvm.presentation.navigation.screen.client.ShoppingBagScreen
import com.dogo.klotinecommercemvvm.presentation.navigation.screen.postsale.PostSaleScreen
import com.dogo.klotinecommercemvvm.presentation.screens.orders.components.Carriers
import com.dogo.klotinecommercemvvm.presentation.screens.orders.components.OrderStatusChip
import com.dogo.klotinecommercemvvm.presentation.screens.orders.components.formatOrderDate
import com.dogo.klotinecommercemvvm.presentation.screens.orders.components.qrBitmap
import com.dogo.klotinecommercemvvm.presentation.screens.orders.components.tone
import com.dogo.klotinecommercemvvm.presentation.screens.orders.detail.components.DeliverDialog
import com.dogo.klotinecommercemvvm.presentation.screens.orders.detail.components.PickupConfirmDialog
import com.dogo.klotinecommercemvvm.presentation.screens.orders.detail.components.ReadyDialog
import com.dogo.klotinecommercemvvm.presentation.screens.orders.detail.components.RefundDialog
import com.dogo.klotinecommercemvvm.presentation.screens.orders.detail.components.ShipDialog
import com.dogo.klotinecommercemvvm.presentation.util.ReceiptPdf
import com.dogo.klotinecommercemvvm.presentation.util.formatPrice
import com.dogo.klotinecommercemvvm.ui.theme.AppTheme
import com.dogo.klotinecommercemvvm.ui.theme.NeuDepth
import com.dogo.klotinecommercemvvm.ui.theme.Radius
import com.dogo.klotinecommercemvvm.ui.theme.Spacing
import com.dogo.klotinecommercemvvm.ui.theme.neumorphic
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun OrderDetailScreen(navController: NavHostController, vm: OrderDetailViewModel = hiltViewModel()) {
    val messenger = LocalAppMessenger.current
    LaunchedEffect(Unit) {
        vm.events.collect { event ->
            when (event) {
                is OrderDetailEvent.Success -> messenger.show(event.message, MessageType.Success)
                is OrderDetailEvent.Error -> messenger.show(event.message, MessageType.Error)
                is OrderDetailEvent.Info -> messenger.show(event.message, MessageType.Info)
                OrderDetailEvent.OpenCart -> navController.navigate(ShoppingBagScreen.shoppingBag.route)
            }
        }
    }

    val order = (vm.orderResponse as? Resource.Success)?.data

    Scaffold(
        containerColor = AppTheme.colors.screen,
        topBar = { DefaultTopBar(title = "Pedido #${vm.orderId}", upAvailable = true, navController = navController) },
        bottomBar = { if (order != null) ActionBar(order, vm) }
    ) { paddingValues ->
        when (val response = vm.orderResponse) {
            null, Resource.Loading -> Column(Modifier.fillMaxSize().padding(paddingValues)) {
                if (vm.working) {
                    Text(
                        "Confirmando el pago con Mercado Pago…",
                        modifier = Modifier.fillMaxWidth().padding(top = Spacing.lg),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyMedium,
                        color = AppTheme.colors.textSecondary
                    )
                }
                SkeletonDetail()
            }
            is Resource.Failure -> ErrorStateView(message = response.message, onRetry = { vm.load() }, paddingValues = paddingValues)
            is Resource.Success -> OrderDetailContent(paddingValues, response.data, vm, navController)
        }
    }

    if (vm.showShipDialog) {
        ShipDialog(working = vm.working, onConfirm = vm::markShipped, onDismiss = { if (!vm.working) vm.showShipDialog = false })
    }
    if (vm.showDeliverDialog) {
        DeliverDialog(working = vm.working, onConfirm = vm::markDelivered, onDismiss = { if (!vm.working) vm.showDeliverDialog = false })
    }
    if (vm.showReadyDialog) {
        ReadyDialog(working = vm.working, onConfirm = vm::markReadyForPickup, onDismiss = { if (!vm.working) vm.showReadyDialog = false })
    }
    if (vm.showPickupDialog) {
        PickupConfirmDialog(
            orderId = vm.orderId,
            working = vm.working,
            onConfirm = { vm.confirmPickup(it) },
            onDismiss = { if (!vm.working) vm.showPickupDialog = false }
        )
    }
    if (vm.showRefundDialog && order != null) {
        val refundable = (order.payment?.amount ?: order.totalValue) - (order.refundedTotal ?: 0.0)
        RefundDialog(
            maxAmount = refundable,
            working = vm.working,
            onConfirm = vm::refund,
            onDismiss = { if (!vm.working) vm.showRefundDialog = false }
        )
    }
}

@Composable
private fun OrderDetailContent(paddingValues: PaddingValues, order: Order, vm: OrderDetailViewModel, navController: NavHostController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val messenger = LocalAppMessenger.current
    val c = AppTheme.colors

    Column(
        modifier = Modifier
            .padding(paddingValues)
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Spacing.screenH, vertical = Spacing.md),
        verticalArrangement = Arrangement.spacedBy(Spacing.lg)
    ) {
        // estado y línea de tiempo
        NeuSection(title = null) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Pedido #${order.id}", style = MaterialTheme.typography.titleLarge, color = c.textPrimary)
                    Text("Creado ${formatOrderDate(order.createdAt)}", style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                }
                OrderStatusChip(order.orderStatus)
            }
            Spacer(Modifier.height(Spacing.sm))
            StatusTimeline(order)
        }

        // pago pendiente (cliente)
        if (order.orderStatus == OrderStatus.PENDIENTE_PAGO && !vm.admin) {
            NeuSection(title = "Pago pendiente", icon = Icons.Default.Lock) {
                Text(
                    text = if (order.payment?.status == "rejected") "Tu último intento de pago fue rechazado."
                    else "Aún no recibimos la confirmación de tu pago.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = c.textPrimary
                )
                if (!order.paymentUrl.isNullOrBlank()) {
                    NeuButton(
                        "Pagar ahora",
                        onClick = { CustomTabsIntent.Builder().build().launchUrl(context, Uri.parse(order.paymentUrl)) },
                        modifier = Modifier.fillMaxWidth(),
                        icon = Icons.Default.Lock
                    )
                }
                NeuButton(
                    if (vm.working) "Verificando…" else "Ya pagué, verificar",
                    onClick = { vm.verifyPayment() },
                    modifier = Modifier.fillMaxWidth(),
                    variant = ButtonVariant.Secondary,
                    icon = Icons.Default.Refresh,
                    loading = vm.working
                )
            }
        }

        if (order.isPickup) PickupSection(order, vm.admin) else ShippingSection(order, vm.admin)

        // productos y totales
        NeuSection(title = "Productos", icon = AppIcons.Package) {
            order.products.orEmpty().forEachIndexed { index, item ->
                if (index > 0) NeuDivider(Modifier.padding(vertical = 4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(56.dp).neumorphic(c, Radius.sm, NeuDepth.Inset(2.dp)).padding(3.dp)) {
                        AppAsyncImage(
                            variant = ImageVariant.Small,
                            modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(8.dp)),
                            model = item.product?.image1,
                            contentDescription = null,
                            contentScale = ContentScale.Crop
                        )
                    }
                    Spacer(Modifier.width(Spacing.md))
                    Column(Modifier.weight(1f)) {
                        Text(item.product?.name ?: "Producto", style = MaterialTheme.typography.bodyMedium, color = c.textPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Text("${item.quantity ?: 0} × ${formatPrice(item.unitPrice)}", style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                    }
                    Text(formatPrice(item.unitPrice * (item.quantity ?: 0)), style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
                }
            }
            NeuDivider(Modifier.padding(vertical = 6.dp))
            // subtotal e IVA ya vienen con el descuento repartido: productos (con IVA) - descuento = total
            val discount = order.discountTotal ?: 0.0
            if (discount > 0) {
                KeyValueRow("Productos", formatPrice(order.totalValue + discount))
                KeyValueRow("Descuento ${order.couponCode.orEmpty()}".trim(), "- " + formatPrice(discount), valueColor = c.success)
            }
            KeyValueRow("Total", formatPrice(order.totalValue), emphasize = true, valueColor = c.primary)
            if (order.subtotal != null && (order.taxTotal ?: 0.0) > 0) {
                Text(
                    "Incluye IVA ${formatPrice(order.taxTotal ?: 0.0)} (base ${formatPrice(order.subtotal)})",
                    style = MaterialTheme.typography.bodySmall, color = c.textSecondary
                )
            }
            if ((order.refundedTotal ?: 0.0) > 0) {
                KeyValueRow("Reembolsado", "- " + formatPrice(order.refundedTotal ?: 0.0), valueColor = c.danger)
            }
        }

        // comprobante: solo con pago confirmado
        val payment = order.payment
        if (payment != null && order.hasConfirmedPayment) {
            NeuSection(title = "Comprobante de pago", icon = AppIcons.Receipt) {
                // ticket hundido: monto destacado arriba y el detalle en filas, como un recibo impreso
                NeuWell(Modifier.fillMaxWidth(), contentPadding = PaddingValues(Spacing.lg)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier.size(40.dp).neumorphic(c, CircleShape, NeuDepth.Low, c.successSoft),
                            contentAlignment = Alignment.Center
                        ) { Icon(AppIcons.DoneAll, null, tint = c.success, modifier = Modifier.size(22.dp)) }
                        Spacer(Modifier.width(Spacing.md))
                        Column(Modifier.weight(1f)) {
                            Text(payment.statusLabel, style = MaterialTheme.typography.titleSmall, color = c.success)
                            Text(formatOrderDate(payment.dateApproved ?: payment.createdAt), style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                        }
                        if (payment.isTest) StatusBadge("Prueba", Tone.Warning)
                    }
                    Text(
                        payment.amount?.let { formatPrice(it) } ?: "-",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = c.textPrimary,
                        modifier = Modifier.fillMaxWidth().padding(vertical = Spacing.md),
                        textAlign = TextAlign.Center
                    )
                    NeuDivider(Modifier.padding(bottom = Spacing.sm))
                    KeyValueRow("Pedido", "#${order.id}")
                    KeyValueRow("N° de operación", payment.mpPaymentId?.toString() ?: "-")
                    KeyValueRow("Medio de pago", payment.methodLabel)
                    payment.installments?.takeIf { it > 1 }?.let { KeyValueRow("Cuotas", it.toString()) }
                    if ((order.discountTotal ?: 0.0) > 0) KeyValueRow("Descuento", "- " + formatPrice(order.discountTotal ?: 0.0), valueColor = c.success)
                }
                Spacer(Modifier.height(Spacing.xs))
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                    NeuButton(
                        "Guardar PDF",
                        modifier = Modifier.weight(1f),
                        variant = ButtonVariant.Secondary,
                        size = ButtonSize.Medium,
                        icon = AppIcons.Download,
                        onClick = {
                            scope.launch {
                                try {
                                    val file = withContext(Dispatchers.IO) { ReceiptPdf.create(context, order) }
                                    val saved = withContext(Dispatchers.IO) { ReceiptPdf.saveToDownloads(context, file) }
                                    if (saved) messenger.show("PDF guardado en Descargas/Dievapp", MessageType.Success)
                                    else ReceiptPdf.share(context, file)
                                } catch (e: Exception) {
                                    messenger.show("No se pudo guardar el comprobante", MessageType.Error)
                                }
                            }
                        }
                    )
                    NeuButton(
                        "Compartir",
                        modifier = Modifier.weight(1f),
                        variant = ButtonVariant.Secondary,
                        size = ButtonSize.Medium,
                        icon = Icons.Default.Share,
                        onClick = {
                            scope.launch {
                                try {
                                    val file = withContext(Dispatchers.IO) { ReceiptPdf.create(context, order) }
                                    ReceiptPdf.share(context, file)
                                } catch (e: Exception) {
                                    messenger.show("No se pudo generar el comprobante", MessageType.Error)
                                }
                            }
                        }
                    )
                }
            }
        }

        if (vm.refunds.isNotEmpty()) {
            NeuSection(title = "Reembolsos", icon = AppIcons.Money) {
                vm.refunds.forEach { r ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(r.reason ?: if (r.returnId != null) "Devolución #${r.returnId}" else "Reembolso", style = MaterialTheme.typography.bodyMedium, color = c.textPrimary)
                            Text(formatOrderDate(r.createdAt) + if (r.testMode) " · prueba" else "", style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                        }
                        Text("- " + formatPrice(r.amount), style = MaterialTheme.typography.titleSmall, color = c.danger)
                    }
                }
            }
        }

        // posventa
        PostSaleActions(order, vm, navController)

        Spacer(Modifier.height(Spacing.sm))
    }
}

@Composable
private fun PostSaleActions(order: Order, vm: OrderDetailViewModel, navController: NavHostController) {
    val status = order.orderStatus
    if (vm.admin) {
        val refundable = (order.payment?.amount ?: 0.0) - (order.refundedTotal ?: 0.0)
        if (order.hasConfirmedPayment && refundable > 0.5) {
            NeuButton(
                "Reembolsar",
                onClick = { vm.showRefundDialog = true },
                modifier = Modifier.fillMaxWidth(),
                variant = ButtonVariant.Secondary,
                icon = AppIcons.Money
            )
        }
        return
    }
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
        if (status != OrderStatus.PENDIENTE_PAGO && !order.products.isNullOrEmpty()) {
            NeuButton(
                "Volver a comprar",
                onClick = { vm.reorder() },
                modifier = Modifier.fillMaxWidth(),
                variant = ButtonVariant.Primary,
                icon = AppIcons.Replay,
                loading = vm.reordering
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
            if (status == OrderStatus.ENTREGADO) {
                NeuButton(
                    "Devolver",
                    onClick = { navController.navigate(PostSaleScreen.returnNew(order.id)) },
                    modifier = Modifier.weight(1f),
                    variant = ButtonVariant.Secondary,
                    size = ButtonSize.Medium,
                    icon = AppIcons.ReturnArrow
                )
            }
            NeuButton(
                "Ayuda",
                onClick = { navController.navigate(PostSaleScreen.support(order = order.id)) },
                modifier = Modifier.weight(1f),
                variant = ButtonVariant.Secondary,
                size = ButtonSize.Medium,
                icon = AppIcons.Chat
            )
        }
    }
}

@Composable
private fun ShippingSection(order: Order, admin: Boolean) {
    val context = LocalContext.current
    val messenger = LocalAppMessenger.current
    val c = AppTheme.colors
    NeuSection(title = "Envío", icon = AppIcons.Shipping) {
        when {
            !order.carrier.isNullOrBlank() -> {
                KeyValueRow("Transportadora", order.carrier)
                order.shippedAt?.let { KeyValueRow("Enviado", formatOrderDate(it)) }
                order.deliveredAt?.let { KeyValueRow("Entregado", formatOrderDate(it)) }
                // guía en un campo hundido con su botón de copiar en relieve, como el resto del sistema
                Row(
                    Modifier.fillMaxWidth().padding(top = Spacing.xs),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                ) {
                    NeuWell(Modifier.weight(1f), shape = Radius.pill, contentPadding = PaddingValues(horizontal = Spacing.lg, vertical = 10.dp)) {
                        Text("Número de guía", style = MaterialTheme.typography.labelSmall, color = c.textTertiary)
                        Text(
                            order.trackingNumber.orEmpty().ifBlank { "-" },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = c.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    NeuIconButton(AppIcons.Copy, "Copiar guía", {
                        copy(context, order.trackingNumber.orEmpty())
                        messenger.show("Guía copiada", MessageType.Success)
                    }, size = 48.dp, tint = c.primary)
                }
                NeuButton("Rastrear envío", {
                    copy(context, order.trackingNumber.orEmpty())
                    val url = Carriers.trackingUrl(order.carrier, order.trackingNumber.orEmpty())
                    CustomTabsIntent.Builder().build().launchUrl(context, Uri.parse(url))
                }, Modifier.fillMaxWidth(), variant = ButtonVariant.Secondary, size = ButtonSize.Medium, icon = AppIcons.Shipping)
            }
            order.orderStatus == OrderStatus.PENDIENTE_PAGO ->
                Text("Se prepara cuando el pago esté confirmado.", style = MaterialTheme.typography.bodyMedium, color = c.textSecondary)
            else -> Text(
                if (admin) "Empácalo y entrégalo a la transportadora; luego márcalo en camino con el número de guía."
                else "Estamos empacando tu pedido. Te avisaremos con el número de guía cuando salga con la transportadora.",
                style = MaterialTheme.typography.bodyMedium,
                color = c.textSecondary
            )
        }
        NeuDivider(Modifier.padding(vertical = 6.dp))
        if (admin && order.client != null) {
            KeyValueRow("Recibe", order.client.fullName)
            order.client.phone?.let { KeyValueRow("Teléfono", it) }
            order.client.email?.let { KeyValueRow("Correo", it) }
        }
        KeyValueRow("Dirección", order.address?.address ?: "-")
        val place = listOfNotNull(order.address?.municipality, order.address?.department).joinToString(", ")
        if (place.isNotBlank()) KeyValueRow("Ciudad", place)
        if (admin) {
            NeuButton("Copiar datos para la guía", {
                val text = listOfNotNull(order.client?.fullName, order.client?.phone, order.address?.address, place.ifBlank { null }).joinToString("\n")
                copy(context, text)
                messenger.show("Datos de envío copiados", MessageType.Success)
            }, Modifier.fillMaxWidth(), variant = ButtonVariant.Secondary, size = ButtonSize.Medium, icon = AppIcons.Copy)
        }
    }
}

@Composable
private fun PickupSection(order: Order, admin: Boolean) {
    val context = LocalContext.current
    val c = AppTheme.colors
    val point = order.pickupPoint
    NeuSection(title = "Recogida en tienda", icon = AppIcons.Store) {
        if (point != null) {
            Text(point.name, style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
            Text(listOfNotNull(point.address, point.city).joinToString(", "), style = MaterialTheme.typography.bodyMedium, color = c.textSecondary)
            point.schedule?.let { KeyValueRow("Horario", it) }
            point.phone?.let { KeyValueRow("Teléfono", it) }
            point.instructions?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = c.textTertiary) }
            if (point.lat != null && point.lng != null) {
                NeuButton("Cómo llegar", {
                    val uri = Uri.parse("geo:${point.lat},${point.lng}?q=${point.lat},${point.lng}(${Uri.encode(point.name)})")
                    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, uri)) }
                }, variant = ButtonVariant.Secondary, size = ButtonSize.Small, icon = Icons.Default.LocationOn)
            }
        }
        if (admin && order.client != null) {
            NeuDivider(Modifier.padding(vertical = 6.dp))
            KeyValueRow("Recoge", order.client.fullName)
            order.client.phone?.let { KeyValueRow("Teléfono", it) }
        }
        val status = order.orderStatus
        when {
            status == OrderStatus.PENDIENTE_PAGO ->
                Text("Se prepara cuando el pago esté confirmado.", style = MaterialTheme.typography.bodyMedium, color = c.textSecondary)
            status == OrderStatus.ENTREGADO -> order.deliveredAt?.let { KeyValueRow("Recogido", formatOrderDate(it)) }
            !admin && order.pickupQrPayload != null && (status == OrderStatus.LISTO_RECOGER || status == OrderStatus.EMPACANDO) -> {
                NeuDivider(Modifier.padding(vertical = 6.dp))
                Text(
                    if (status == OrderStatus.LISTO_RECOGER) "Tu pedido está listo. Muestra este código en el punto de recogida."
                    else "Te avisaremos cuando esté listo. Guarda este código para recogerlo.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = c.textSecondary
                )
                PickupCode(order.pickupQrPayload!!, order.pickupCode.orEmpty())
            }
            admin && status == OrderStatus.LISTO_RECOGER ->
                Text("Pide al cliente su código o escanea su QR para entregar.", style = MaterialTheme.typography.bodyMedium, color = c.textSecondary)
        }
    }
}

@Composable
private fun PickupCode(payload: String, code: String) {
    val c = AppTheme.colors
    val bitmap = remember(payload) { qrBitmap(payload).asImageBitmap() }
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
        // el QR siempre va sobre blanco (también en tema oscuro) para que el lector lo lea
        Box(
            Modifier
                .size(212.dp)
                .neumorphic(c, Radius.md, NeuDepth.Medium)
                .padding(10.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(QrQuietZone) // el QR necesita fondo blanco en ambos temas para leerse
                .padding(6.dp)
        ) {
            Image(bitmap, contentDescription = "Código QR de recogida", modifier = Modifier.fillMaxSize())
        }
        Text(
            code,
            modifier = Modifier
                .neumorphic(c, Radius.pill, NeuDepth.Inset(3.dp))
                .padding(horizontal = 22.dp, vertical = 10.dp)
                .semantics { contentDescription = "Código de recogida ${code.toCharArray().joinToString(" ")}" },
            style = MaterialTheme.typography.headlineSmall.copy(fontFamily = FontFamily.Monospace, letterSpacing = 6.sp),
            color = c.textPrimary,
            fontWeight = FontWeight.Bold
        )
    }
}

// botón inferior del admin según el estado
@Composable
private fun ActionBar(order: Order, vm: OrderDetailViewModel) {
    if (!vm.admin) return
    val status = order.orderStatus
    val (text, icon, action) = when {
        (status == OrderStatus.EMPACANDO || status == OrderStatus.DESCONOCIDO) && order.isPickup ->
            Triple("Listo para recoger", AppIcons.Store, { vm.showReadyDialog = true })
        status == OrderStatus.EMPACANDO || status == OrderStatus.DESCONOCIDO ->
            Triple("Marcar en camino", AppIcons.Shipping, { vm.showShipDialog = true })
        status == OrderStatus.EN_CAMINO -> Triple("Marcar entregado", Icons.Default.Check, { vm.showDeliverDialog = true })
        status == OrderStatus.LISTO_RECOGER -> Triple("Confirmar entrega", AppIcons.QrCode, { vm.showPickupDialog = true })
        else -> return
    }
    Box(Modifier.fillMaxWidth().background(AppTheme.colors.screen).navigationBarsPadding().padding(horizontal = Spacing.screenH, vertical = Spacing.md)) {
        NeuButton(text, action, Modifier.fillMaxWidth(), icon = icon, enabled = !vm.working, size = ButtonSize.Large)
    }
}

private data class Step(val label: String, val icon: ImageVector, val date: String?)

// pagado -> en camino / listo -> entregado / recogido
@Composable
private fun StatusTimeline(order: Order) {
    val c = AppTheme.colors
    val status = order.orderStatus
    val steps = if (order.isPickup) listOf(
        Step("Pagado · preparando", AppIcons.Package, order.paidAt),
        Step("Listo para recoger", AppIcons.Store, order.readyAt),
        Step("Recogido", Icons.Default.Check, order.deliveredAt)
    ) else listOf(
        Step("Pagado · empacando", AppIcons.Package, order.paidAt),
        Step("En camino", AppIcons.Shipping, order.shippedAt),
        Step("Entregado", Icons.Default.Check, order.deliveredAt)
    )
    val reached = when (status) {
        OrderStatus.PENDIENTE_PAGO, OrderStatus.CANCELADO -> 0
        OrderStatus.EMPACANDO, OrderStatus.DESCONOCIDO -> 1
        OrderStatus.EN_CAMINO, OrderStatus.LISTO_RECOGER -> 2
        OrderStatus.ENTREGADO -> 3
        OrderStatus.REEMBOLSADO -> steps.count { it.date != null }.coerceAtLeast(1)
    }
    val (accent, soft) = status.tone().colors(c)
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        steps.forEachIndexed { index, step ->
            val done = index < reached
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(38.dp)
                        .neumorphic(c, CircleShape, if (done) NeuDepth.Low else NeuDepth.Inset(3.dp), if (done) soft else c.sunken),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(step.icon, contentDescription = null, tint = if (done) accent else c.disabledContent, modifier = Modifier.size(18.dp))
                }
                Spacer(Modifier.width(Spacing.md))
                Column {
                    Text(
                        step.label,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (done) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (done) c.textPrimary else c.textTertiary
                    )
                    if (done && step.date != null) Text(formatOrderDate(step.date), style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                }
            }
        }
    }
}

private fun copy(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("pedido", text))
}


// zona de silencio del QR: siempre blanca (los lectores fallan con fondos oscuros)
private val QrQuietZone = androidx.compose.ui.graphics.Color(0xFFFFFFFF)
