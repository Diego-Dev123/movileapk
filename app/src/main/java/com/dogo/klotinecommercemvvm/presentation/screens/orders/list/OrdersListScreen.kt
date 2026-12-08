package com.dogo.klotinecommercemvvm.presentation.screens.orders.list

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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavHostController
import com.dogo.klotinecommercemvvm.domain.model.Order
import com.dogo.klotinecommercemvvm.domain.util.Resource
import com.dogo.klotinecommercemvvm.presentation.components.AppIcons
import com.dogo.klotinecommercemvvm.presentation.components.DefaultTopBar
import com.dogo.klotinecommercemvvm.presentation.components.EmptyStateView
import com.dogo.klotinecommercemvvm.presentation.components.ErrorStateView
import com.dogo.klotinecommercemvvm.presentation.components.LocalAppMessenger
import com.dogo.klotinecommercemvvm.presentation.components.MessageType
import com.dogo.klotinecommercemvvm.presentation.components.NeuChip
import com.dogo.klotinecommercemvvm.presentation.components.NeuSurface
import com.dogo.klotinecommercemvvm.presentation.components.SkeletonList
import com.dogo.klotinecommercemvvm.presentation.components.StatusBadge
import com.dogo.klotinecommercemvvm.presentation.components.Tone
import com.dogo.klotinecommercemvvm.presentation.components.bottomBarContentPadding
import com.dogo.klotinecommercemvvm.presentation.components.enterStagger
import com.dogo.klotinecommercemvvm.presentation.navigation.screen.orders.OrdersScreen
import com.dogo.klotinecommercemvvm.presentation.screens.orders.components.OrderStatusChip
import com.dogo.klotinecommercemvvm.presentation.screens.orders.components.formatOrderDate
import com.dogo.klotinecommercemvvm.presentation.util.formatPrice
import com.dogo.klotinecommercemvvm.ui.theme.AppTheme
import com.dogo.klotinecommercemvvm.ui.theme.NeuDepth
import com.dogo.klotinecommercemvvm.ui.theme.Radius
import com.dogo.klotinecommercemvvm.ui.theme.Spacing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrdersListScreen(
    navController: NavHostController,
    admin: Boolean,
    vm: OrdersListViewModel = hiltViewModel()
) {
    LaunchedEffect(admin) { vm.start(admin) }

    val messenger = LocalAppMessenger.current
    LaunchedEffect(Unit) {
        vm.errors.collect { messenger.show(it, MessageType.Error) }
    }

    // al volver al frente (p. ej. desde el detalle) se recarga sin parpadeo
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(lifecycle) {
        var first = true
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                if (first) first = false else vm.load(silent = true)
            }
        }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }

    Scaffold(
        containerColor = AppTheme.colors.screen,
        topBar = { DefaultTopBar(title = if (admin) "Pedidos" else "Mis pedidos") }
    ) { paddingValues ->
        Column(modifier = Modifier.padding(paddingValues).fillMaxSize()) {
            when (val response = vm.ordersResponse) {
                null, Resource.Loading -> SkeletonList(imageOnSide = false, count = 4)
                is Resource.Failure -> ErrorStateView(message = response.message, onRetry = { vm.load() })
                is Resource.Success -> {
                    val orders = response.data
                    FilterRow(vm, orders)
                    val visible = orders.filter { vm.filter.matches(it) }
                    PullToRefreshBox(
                        modifier = Modifier.fillMaxSize(),
                        isRefreshing = vm.refreshing,
                        onRefresh = vm::refresh
                    ) {
                        if (visible.isEmpty()) {
                            EmptyStateView(
                                message = if (orders.isEmpty()) {
                                    if (admin) "Aún no hay pedidos." else "Aún no has hecho pedidos."
                                } else "No hay pedidos en \"${vm.filter.label}\".",
                                icon = AppIcons.Shipping
                            )
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(
                                    start = Spacing.screenH, end = Spacing.screenH, top = Spacing.sm,
                                    bottom = bottomBarContentPadding().calculateBottomPadding()
                                ),
                                verticalArrangement = Arrangement.spacedBy(Spacing.lg)
                            ) {
                                itemsIndexed(visible, key = { _, it -> it.id }) { index, order ->
                                    OrderCard(
                                        modifier = Modifier.animateItem().enterStagger(index),
                                        order = order,
                                        admin = admin,
                                        onClick = {
                                            navController.navigate(OrdersScreen.detail.pass(order.id, admin)) { launchSingleTop = true }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterRow(vm: OrdersListViewModel, orders: List<Order>) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = Spacing.screenH, vertical = Spacing.md),
        horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
    ) {
        items(OrderFilter.entries) { filter ->
            val count = vm.count(orders, filter)
            NeuChip(
                text = filter.label,
                selected = vm.filter == filter,
                onClick = { vm.filter = filter },
                count = count.takeIf { it > 0 && filter != OrderFilter.TODOS }
            )
        }
    }
}

@Composable
private fun OrderCard(modifier: Modifier, order: Order, admin: Boolean, onClick: () -> Unit) {
    val c = AppTheme.colors
    NeuSurface(modifier = modifier.fillMaxWidth(), shape = Radius.lg, depth = NeuDepth.Medium, onClick = onClick) {
        Column(Modifier.padding(Spacing.lg), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Pedido #${order.id}", style = MaterialTheme.typography.titleMedium, color = c.textPrimary)
                    Text(formatOrderDate(order.paidAt ?: order.createdAt), style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                }
                OrderStatusChip(order.orderStatus)
            }
            if (admin && order.client != null) {
                Text(
                    text = "${order.client.fullName} · " + if (order.isPickup) (order.pickupPoint?.name ?: "Recogida") else (order.address?.municipality ?: order.address?.address.orEmpty()),
                    style = MaterialTheme.typography.bodyMedium,
                    color = c.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = order.products.orEmpty().joinToString(", ") { "${it.product?.name ?: "Producto"} ×${it.quantity ?: 0}" },
                style = MaterialTheme.typography.bodySmall,
                color = c.textSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                if (order.isPickup) StatusBadge("Recogida", Tone.Neutral, icon = AppIcons.Store)
                else order.carrier?.let {
                    Text("$it · guía ${order.trackingNumber.orEmpty()}", style = MaterialTheme.typography.bodySmall, color = c.textTertiary, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                }
                Row(Modifier.weight(1f), horizontalArrangement = Arrangement.End) {
                    Text(formatPrice(order.totalValue), style = MaterialTheme.typography.titleMedium, color = c.primary)
                }
            }
        }
    }
}
