package com.dogo.klotinecommercemvvm.presentation.components

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavHostController
import com.dogo.klotinecommercemvvm.domain.model.Order
import com.dogo.klotinecommercemvvm.domain.model.OrderStatus
import com.dogo.klotinecommercemvvm.domain.useCase.auth.AuthUseCase
import com.dogo.klotinecommercemvvm.domain.useCase.orders.OrdersUseCase
import com.dogo.klotinecommercemvvm.domain.util.Resource
import com.dogo.klotinecommercemvvm.notification.AppDeepLinks
import com.dogo.klotinecommercemvvm.notification.AppNotifications
import com.dogo.klotinecommercemvvm.notification.OrderBadges
import com.dogo.klotinecommercemvvm.notification.OrderEvents
import com.dogo.klotinecommercemvvm.notification.OrderStatusStore
import com.dogo.klotinecommercemvvm.notification.PushTokenRegistrar
import com.dogo.klotinecommercemvvm.presentation.navigation.Graph
import com.dogo.klotinecommercemvvm.presentation.navigation.screen.orders.OrdersScreen
import com.dogo.klotinecommercemvvm.presentation.util.formatPrice
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NotificationBootstrapViewModel @Inject constructor(
    registrar: PushTokenRegistrar,
    private val ordersUseCase: OrdersUseCase,
    private val authUseCase: AuthUseCase,
    private val engagement: com.dogo.klotinecommercemvvm.domain.useCase.engagement.EngagementUseCases,
    private val postSale: com.dogo.klotinecommercemvvm.domain.useCase.postsale.PostSaleUseCases,
    @ApplicationContext private val context: Context
) : ViewModel() {

    // corazones y "avísame" en todas las pantallas del cliente
    fun loadLists() = viewModelScope.launch {
        (engagement.favoriteIds() as? Resource.Success)?.let { com.dogo.klotinecommercemvvm.notification.UserLists.setFavorites(it.data) }
        (engagement.alertIds() as? Resource.Success)?.let { com.dogo.klotinecommercemvvm.notification.UserLists.setAlerts(it.data) }
    }

    private var watchJob: Job? = null

    init {
        // con sesión iniciada: el backend sabe a qué celular avisar (push)
        registrar.register()
    }

    // con la app abierta revisa los pedidos: avisa aunque Firebase no esté configurado y actualiza el contador
    fun startWatching(isAdmin: Boolean) {
        if (watchJob?.isActive == true) return
        watchJob = viewModelScope.launch {
            while (isActive) {
                check(isAdmin)
                // mensajes de soporte sin leer (sirve también sin Firebase)
                (postSale.unread() as? Resource.Success)?.let {
                    com.dogo.klotinecommercemvvm.notification.SupportBadges.set(it.data.count.toInt())
                }
                // admin: devoluciones que esperan aprobación
                if (isAdmin) (postSale.allReturns("SOLICITADA") as? Resource.Success)?.let {
                    com.dogo.klotinecommercemvvm.notification.ReturnBadges.set(it.data.size)
                }
                delay(WATCH_INTERVAL_MS)
            }
        }
    }

    fun stopWatching() {
        watchJob?.cancel()
    }

    private suspend fun check(isAdmin: Boolean) {
        val result = if (isAdmin) {
            ordersUseCase.findAll()
        } else {
            val id = authUseCase.getSessionData().first().user?.id ?: return
            ordersUseCase.findByUser(id.toString())
        }
        val orders = (result as? Resource.Success)?.data ?: return

        // admin: por empacar; cliente: pedidos en curso (incluye los listos para recoger en tienda)
        OrderBadges.set(orders.count {
            if (isAdmin) it.orderStatus == OrderStatus.EMPACANDO
            else it.orderStatus == OrderStatus.EMPACANDO || it.orderStatus == OrderStatus.EN_CAMINO ||
                    it.orderStatus == OrderStatus.LISTO_RECOGER
        })

        val audience = if (isAdmin) "admin" else "client"
        val store = OrderStatusStore(context)
        val firstRun = !store.hasBaseline(audience)
        for (order in orders) {
            val status = order.orderStatus
            val previous = store.get(audience, order.id)
            if (previous == status.name) continue
            store.put(audience, order.id, status.name)
            if (!firstRun) {
                notifyChange(isAdmin, order, previous)
                OrderEvents.notifyChanged(order.id)
            }
        }
        store.markBaseline(audience)
    }

    private fun notifyChange(isAdmin: Boolean, order: Order, previous: String?) {
        val paidNow = order.orderStatus == OrderStatus.EMPACANDO &&
                (previous == null || previous == OrderStatus.PENDIENTE_PAGO.name)
        val audience = if (isAdmin) "admin" else "client"
        val (title, body) = when {
            isAdmin && paidNow -> "¡Te pagaron! Pedido #${order.id}" to
                    order.products.orEmpty().joinToString(", ") { "${it.product?.name} x${it.quantity}" } +
                    " · " + formatPrice(order.totalValue)
            isAdmin -> return
            paidNow -> "Pago confirmado" to "Tu pedido #${order.id} ya se está empacando"
            order.orderStatus == OrderStatus.EN_CAMINO -> "Tu pedido va en camino" to
                    "Pedido #${order.id} enviado por ${order.carrier}, guía ${order.trackingNumber}"
            order.orderStatus == OrderStatus.LISTO_RECOGER -> "Listo para recoger" to
                    "Tu pedido #${order.id} ya te espera en la tienda. Muestra el código QR al recogerlo"
            order.orderStatus == OrderStatus.ENTREGADO -> "Pedido entregado" to
                    "Tu pedido #${order.id} fue entregado. ¡Gracias por tu compra!"
            else -> return
        }
        AppNotifications.show(context, title, body, order.id, audience)
    }

    private companion object {
        const val WATCH_INTERVAL_MS = 20_000L
    }
}

// en la pantalla de inicio de cada rol: permiso, token, vigilancia de pedidos y pedidos pendientes de abrir
@Composable
fun NotificationBootstrap(
    navController: NavHostController,
    isAdmin: Boolean,
    vm: NotificationBootstrapViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }

    LaunchedEffect(isAdmin) { if (!isAdmin) vm.loadLists() }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    // solo mientras la app está visible
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(lifecycle, isAdmin) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> vm.startWatching(isAdmin)
                Lifecycle.Event.ON_STOP -> vm.stopWatching()
                else -> Unit
            }
        }
        lifecycle.addObserver(observer)
        onDispose {
            lifecycle.removeObserver(observer)
            vm.stopWatching()
        }
    }

    // regreso de Mercado Pago o notificación tocada
    val link by AppDeepLinks.pending.collectAsState()
    LaunchedEffect(link) {
        val target = link ?: return@LaunchedEffect
        if (target.forAdmin != isAdmin) return@LaunchedEffect
        AppDeepLinks.consume(target)
        if (target.route != null) {
            navController.navigate(target.route) { launchSingleTop = true }
            return@LaunchedEffect
        }
        navController.navigate(
            OrdersScreen.detail.pass(target.orderId, isAdmin, target.fromPayment, target.paymentStatus)
        ) {
            launchSingleTop = true
            // después de pagar, "atrás" no vuelve al carrito ni a las direcciones
            if (target.fromPayment) popUpTo(Graph.SHOPPING_BAG) { inclusive = true }
        }
    }
}
