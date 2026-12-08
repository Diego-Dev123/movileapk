package com.dogo.klotinecommercemvvm.presentation.screens.postsale.returns

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavHostController
import com.dogo.klotinecommercemvvm.domain.model.ReturnRequest
import com.dogo.klotinecommercemvvm.domain.model.ReturnStatus
import com.dogo.klotinecommercemvvm.presentation.components.AppIcons
import com.dogo.klotinecommercemvvm.presentation.components.DefaultTopBar
import com.dogo.klotinecommercemvvm.presentation.components.NeuChip
import com.dogo.klotinecommercemvvm.presentation.components.NeuSurface
import com.dogo.klotinecommercemvvm.presentation.components.ResourceView
import com.dogo.klotinecommercemvvm.presentation.components.StatusBadge
import com.dogo.klotinecommercemvvm.presentation.components.Tone
import com.dogo.klotinecommercemvvm.presentation.components.enterStagger
import com.dogo.klotinecommercemvvm.presentation.navigation.screen.postsale.PostSaleScreen
import com.dogo.klotinecommercemvvm.presentation.screens.orders.components.formatOrderDate
import com.dogo.klotinecommercemvvm.presentation.util.formatPrice
import com.dogo.klotinecommercemvvm.ui.theme.AppTheme
import com.dogo.klotinecommercemvvm.ui.theme.NeuDepth
import com.dogo.klotinecommercemvvm.ui.theme.Radius
import com.dogo.klotinecommercemvvm.ui.theme.Spacing

@Composable
fun ReturnsListScreen(navController: NavHostController, admin: Boolean, vm: ReturnsListViewModel = hiltViewModel()) {
    LaunchedEffect(admin) { vm.start(admin) }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(lifecycle) {
        var first = true
        val observer = LifecycleEventObserver { _, e -> if (e == Lifecycle.Event.ON_RESUME) { if (first) first = false else vm.load(silent = true) } }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }
    Scaffold(
        containerColor = AppTheme.colors.screen,
        topBar = { DefaultTopBar(if (admin) "Devoluciones" else "Mis devoluciones", upAvailable = true, navController = navController) }
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            if (admin) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = Spacing.screenH, vertical = Spacing.md),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                ) {
                    items(listOf<ReturnStatus?>(ReturnStatus.SOLICITADA, ReturnStatus.REEMBOLSO_FALLIDO, ReturnStatus.APROBADA, ReturnStatus.RECHAZADA, null)) { s ->
                        NeuChip(s?.label ?: "Todas", selected = vm.filter == s, onClick = { vm.select(s) })
                    }
                }
            }
            ResourceView(
                resource = vm.returns,
                paddingValues = PaddingValues(),
                emptyMessage = if (admin) "No hay devoluciones en este estado." else "Cuando solicites una devolución la verás aquí.",
                emptyIcon = AppIcons.ReturnArrow,
                onRetry = { vm.load() }
            ) { list ->
                LazyColumn(
                    Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = Spacing.screenH, vertical = Spacing.md),
                    verticalArrangement = Arrangement.spacedBy(Spacing.md)
                ) {
                    itemsIndexed(list, key = { _, it -> it.id }) { i, r ->
                        ReturnCard(r, admin, Modifier.animateItem().enterStagger(i)) {
                            navController.navigate(PostSaleScreen.returnDetail(r.id))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReturnCard(r: ReturnRequest, admin: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val c = AppTheme.colors
    NeuSurface(modifier.fillMaxWidth(), shape = Radius.lg, depth = NeuDepth.Medium, onClick = onClick) {
        Column(Modifier.padding(Spacing.lg), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Devolución #${r.id}", style = MaterialTheme.typography.titleMedium, color = c.textPrimary)
                    Text("Pedido #${r.orderId} · ${formatOrderDate(r.createdAt)}", style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                }
                ReturnStatusBadge(r.returnStatus)
            }
            if (admin && r.userName != null) Text(r.userName, style = MaterialTheme.typography.bodyMedium, color = c.textPrimary)
            Text(r.returnReason.label, style = MaterialTheme.typography.bodySmall, color = c.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                if (r.testMode) StatusBadge("Prueba", Tone.Warning)
                Text(
                    r.items.orEmpty().joinToString(", ") { "${it.name ?: "Producto"} ×${it.quantity}" },
                    style = MaterialTheme.typography.bodySmall, color = c.textTertiary, maxLines = 1, overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(formatPrice(r.refundAmount ?: r.requestedAmount ?: 0.0), style = MaterialTheme.typography.titleSmall, color = c.primary)
            }
        }
    }
}
