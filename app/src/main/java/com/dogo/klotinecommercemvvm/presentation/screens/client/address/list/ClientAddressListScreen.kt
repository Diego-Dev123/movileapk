package com.dogo.klotinecommercemvvm.presentation.screens.client.address.list

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.dogo.klotinecommercemvvm.domain.model.QuoteLine
import com.dogo.klotinecommercemvvm.presentation.components.AppIcons
import com.dogo.klotinecommercemvvm.presentation.components.ButtonSize
import com.dogo.klotinecommercemvvm.presentation.components.LocalAppMessenger
import com.dogo.klotinecommercemvvm.presentation.components.MessageType
import com.dogo.klotinecommercemvvm.presentation.components.NeuButton
import com.dogo.klotinecommercemvvm.presentation.components.NeuIconButton
import com.dogo.klotinecommercemvvm.presentation.components.NeuOptionRow
import com.dogo.klotinecommercemvvm.presentation.components.NeuSegmented
import com.dogo.klotinecommercemvvm.presentation.components.NeuTopBar
import com.dogo.klotinecommercemvvm.presentation.navigation.screen.client.ShoppingBagScreen
import com.dogo.klotinecommercemvvm.presentation.screens.client.address.form.ADDRESS_SAVED_KEY
import com.dogo.klotinecommercemvvm.presentation.screens.client.address.list.components.CheckoutSummary
import com.dogo.klotinecommercemvvm.presentation.screens.client.address.list.components.CreateCheckoutPreference
import com.dogo.klotinecommercemvvm.presentation.screens.client.address.list.components.GetAddress
import com.dogo.klotinecommercemvvm.ui.theme.AppTheme
import com.dogo.klotinecommercemvvm.ui.theme.Motion
import com.dogo.klotinecommercemvvm.ui.theme.Spacing

@Composable
fun ClientAddressListScreen(
    navController: NavHostController,
    checkout: Boolean = true,
    vm: ClientAddressListViewModel = hiltViewModel()
) {
    val messenger = LocalAppMessenger.current
    // el formulario de dirección se abre desde aquí: el mapa queda listo de antemano
    com.dogo.klotinecommercemvvm.presentation.screens.client.address.form.components.map.PrewarmAddressMap()
    LaunchedEffect(Unit) {
        vm.events.collect { event ->
            when (event) {
                is AddressListEvent.Deleted -> messenger.show(event.message, MessageType.Success)
                is AddressListEvent.Error -> messenger.show(event.message, MessageType.Error)
                is AddressListEvent.Info -> messenger.show(event.message, MessageType.Info)
                is AddressListEvent.Success -> messenger.show(event.message, MessageType.Success)
            }
        }
    }

    // al volver de crear o editar una dirección se recarga la lista
    val savedStateHandle = remember { navController.currentBackStackEntry?.savedStateHandle }
    LaunchedEffect(savedStateHandle) {
        val handle = savedStateHandle ?: return@LaunchedEffect
        handle.getStateFlow(ADDRESS_SAVED_KEY, false).collect { saved ->
            if (saved) {
                handle[ADDRESS_SAVED_KEY] = false
                vm.getSessionData()
            }
        }
    }
    val c = AppTheme.colors
    // al pagar siempre se ofrece recoger en tienda; si no hay puntos, la vista lo explica
    val offersPickup = checkout

    Scaffold(
        containerColor = c.screen,
        topBar = {
            Column {
                NeuTopBar(
                    title = if (!checkout) "Mis direcciones" else if (vm.pickup) "Punto de recogida" else "Dirección de entrega",
                    onBack = { navController.popBackStack() },
                    actions = {
                        if (!vm.pickup) {
                            NeuIconButton(Icons.Default.Add, "Agregar dirección", {
                                navController.navigate(route = ShoppingBagScreen.addressCreate.route)
                            }, tint = c.onPrimary, container = c.primary)
                        }
                    }
                )
                if (offersPickup) {
                    NeuSegmented(
                        options = listOf(false, true),
                        selected = vm.pickup,
                        label = { if (it) "Recoger en tienda" else "Envío a domicilio" },
                        onSelect = vm::setPickupMode,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = Spacing.screenH, vertical = Spacing.sm)
                    )
                }
            }
        },
        bottomBar = {
            if (checkout) Column(
                modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = Spacing.screenH, vertical = Spacing.md),
                verticalArrangement = Arrangement.spacedBy(Spacing.md)
            ) {
                CheckoutSummary(vm = vm)
                NeuButton(
                    text = if (vm.checkoutLoading) "Preparando pago…" else "Pagar con Mercado Pago",
                    onClick = { vm.createCheckoutPreference() },
                    modifier = Modifier.fillMaxWidth(),
                    size = ButtonSize.Large,
                    icon = Icons.Default.Lock,
                    loading = vm.checkoutLoading,
                    // sin stock suficiente no se puede pagar
                    enabled = vm.quote?.lines.orEmpty().none { line: QuoteLine -> (line.available ?: Int.MAX_VALUE) < line.quantity }
                )
            }
        }
    ) { paddingValues ->
        AnimatedContent(
            targetState = vm.pickup && offersPickup,
            transitionSpec = { fadeIn(Motion.enter()) togetherWith fadeOut(Motion.exit()) },
            label = "delivery"
        ) { pickup ->
            if (pickup && vm.pickupPoints.isEmpty()) {
                val error = vm.pickupError
                when {
                    vm.pickupLoading -> com.dogo.klotinecommercemvvm.presentation.screens.client.address.list.components.AddressListSkeleton(paddingValues = paddingValues)
                    error != null -> com.dogo.klotinecommercemvvm.presentation.components.ErrorStateView(
                        message = error,
                        onRetry = vm::retryPickupPoints,
                        paddingValues = paddingValues
                    )
                    else -> com.dogo.klotinecommercemvvm.presentation.components.EmptyStateView(
                        message = "La tienda aún no tiene puntos de recogida activos. Por ahora elige envío a domicilio.",
                        paddingValues = paddingValues,
                        icon = AppIcons.Store,
                        title = "Sin puntos de recogida",
                        actionText = "Envío a domicilio",
                        onAction = { vm.setPickupMode(false) }
                    )
                }
            } else if (pickup) {
                LazyColumn(
                    Modifier.fillMaxSize().padding(paddingValues),
                    contentPadding = PaddingValues(horizontal = Spacing.screenH, vertical = Spacing.md),
                    verticalArrangement = Arrangement.spacedBy(Spacing.md)
                ) {
                    items(vm.pickupPoints, key = { it.id ?: 0L }) { p ->
                        NeuOptionRow(
                            title = p.name,
                            subtitle = listOfNotNull(listOfNotNull(p.address, p.city).joinToString(", "), p.schedule).joinToString("\n"),
                            selected = vm.selectedPointId == p.id,
                            onClick = { vm.selectPoint(p.id) },
                            icon = AppIcons.Store
                        )
                    }
                }
            } else {
                GetAddress(
                    paddingValues = paddingValues,
                    vm = vm,
                    onEdit = { address -> navController.navigate(route = ShoppingBagScreen.addressUpdate.passAddress(address.toJson())) }
                )
            }
        }

        if (checkout) {
            CreateCheckoutPreference(vm = vm)
            // el resumen se recalcula al entrar (precios, stock e IVA pueden haber cambiado)
            LaunchedEffect(Unit) { vm.loadQuote() }
        }
    }
}
