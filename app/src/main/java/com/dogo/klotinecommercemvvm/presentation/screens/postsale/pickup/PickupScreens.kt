package com.dogo.klotinecommercemvvm.presentation.screens.postsale.pickup

import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Icon
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import com.dogo.klotinecommercemvvm.domain.model.Address
import com.dogo.klotinecommercemvvm.presentation.components.NeuSurface
import com.dogo.klotinecommercemvvm.presentation.navigation.screen.postsale.PostSaleScreen
import com.dogo.klotinecommercemvvm.presentation.screens.client.address.form.PICKED_LOCATION_KEY
import com.dogo.klotinecommercemvvm.ui.theme.NeuDepth
import com.dogo.klotinecommercemvvm.ui.theme.Radius
import androidx.compose.ui.unit.dp
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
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
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavHostController
import com.dogo.klotinecommercemvvm.domain.model.ConfirmPickupRequest
import com.dogo.klotinecommercemvvm.domain.model.Order
import com.dogo.klotinecommercemvvm.domain.model.PickupPoint
import com.dogo.klotinecommercemvvm.domain.useCase.postsale.PostSaleUseCases
import com.dogo.klotinecommercemvvm.domain.util.Resource
import com.dogo.klotinecommercemvvm.notification.OrderEvents
import com.dogo.klotinecommercemvvm.presentation.components.AppIcons
import com.dogo.klotinecommercemvvm.presentation.components.ButtonSize
import com.dogo.klotinecommercemvvm.presentation.components.ButtonVariant
import com.dogo.klotinecommercemvvm.presentation.components.DefaultTopBar
import com.dogo.klotinecommercemvvm.presentation.components.KeyValueRow
import com.dogo.klotinecommercemvvm.presentation.components.LocalAppMessenger
import com.dogo.klotinecommercemvvm.presentation.components.MessageType
import com.dogo.klotinecommercemvvm.presentation.components.NeuButton
import com.dogo.klotinecommercemvvm.presentation.components.NeuIconButton
import com.dogo.klotinecommercemvvm.presentation.components.NeuListRow
import com.dogo.klotinecommercemvvm.presentation.components.NeuSection
import com.dogo.klotinecommercemvvm.presentation.components.NeuSheet
import com.dogo.klotinecommercemvvm.presentation.components.NeuSwitch
import com.dogo.klotinecommercemvvm.presentation.components.NeuTextField
import com.dogo.klotinecommercemvvm.presentation.components.ResourceView
import com.dogo.klotinecommercemvvm.presentation.components.StatusBadge
import com.dogo.klotinecommercemvvm.presentation.components.Tone
import com.dogo.klotinecommercemvvm.presentation.components.enterStagger
import com.dogo.klotinecommercemvvm.presentation.navigation.screen.orders.OrdersScreen
import com.dogo.klotinecommercemvvm.presentation.screens.orders.components.parsePickupPayload
import com.dogo.klotinecommercemvvm.presentation.screens.orders.components.pickupScanOptions
import com.dogo.klotinecommercemvvm.ui.theme.AppTheme
import com.dogo.klotinecommercemvvm.ui.theme.Spacing
import com.journeyapps.barcodescanner.ScanContract
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PickupViewModel @Inject constructor(private val postSale: PostSaleUseCases) : ViewModel() {
    var points by mutableStateOf<Resource<List<PickupPoint>>?>(null)
        private set
    var working by mutableStateOf(false)
        private set
    var lastDelivered by mutableStateOf<Order?>(null)
        private set
    var editing by mutableStateOf<PickupPoint?>(null)

    private val _messages = Channel<Pair<String, Boolean>>(Channel.BUFFERED)
    val messages = _messages.receiveAsFlow()

    fun loadPoints() = viewModelScope.launch {
        if (points !is Resource.Success) points = Resource.Loading
        val r = postSale.pickupPoints(all = true)
        if (r is Resource.Success || points !is Resource.Success) points = r
    }

    // QR escaneado o pedido + código escritos a mano
    fun confirm(request: ConfirmPickupRequest) = viewModelScope.launch {
        if (working) return@launch
        working = true
        when (val r = postSale.confirmPickup(request)) {
            is Resource.Success -> {
                lastDelivered = r.data
                OrderEvents.notifyChanged(r.data.id)
                _messages.send("Pedido #${r.data.id} entregado" to false)
            }
            is Resource.Failure -> _messages.send(r.message to true)
            Resource.Loading -> Unit
        }
        working = false
    }

    fun save(point: PickupPoint) = viewModelScope.launch {
        if (working) return@launch
        working = true
        when (val r = postSale.savePickupPoint(point)) {
            is Resource.Success -> {
                editing = null
                loadPoints()
                _messages.send("Punto de recogida guardado" to false)
            }
            is Resource.Failure -> _messages.send(r.message to true)
            Resource.Loading -> Unit
        }
        working = false
    }
}

// admin: entrega en mostrador escaneando el QR del cliente
@Composable
fun PickupConfirmScreen(navController: NavHostController, vm: PickupViewModel = hiltViewModel()) {
    val messenger = LocalAppMessenger.current
    LaunchedEffect(Unit) { vm.messages.collect { (t, e) -> messenger.show(t, if (e) MessageType.Error else MessageType.Success) } }
    var orderId by rememberSaveable { mutableStateOf("") }
    var code by rememberSaveable { mutableStateOf("") }
    var scanError by rememberSaveable { mutableStateOf<String?>(null) }
    val scanner = rememberLauncherForActivityResult(ScanContract()) { result ->
        val raw = result.contents ?: return@rememberLauncherForActivityResult
        if (parsePickupPayload(raw) == null) scanError = "Ese QR no es un código de recogida de Dievapp"
        else {
            scanError = null
            vm.confirm(ConfirmPickupRequest(payload = raw))
        }
    }
    val c = AppTheme.colors
    Scaffold(
        containerColor = c.screen,
        topBar = { DefaultTopBar("Entregar pedido", upAvailable = true, navController = navController) }
    ) { padding ->
        Column(
            Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = Spacing.screenH, vertical = Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.lg)
        ) {
            NeuSection("Escanear QR", icon = AppIcons.QrCode) {
                Text("Pide al cliente que abra su pedido en la app y escanea el código.", style = MaterialTheme.typography.bodyMedium, color = c.textSecondary)
                NeuButton("Abrir cámara", { scanner.launch(pickupScanOptions()) }, Modifier.fillMaxWidth(), icon = AppIcons.Camera, loading = vm.working)
                scanError?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = c.danger) }
            }
            NeuSection("O escribe el código", icon = AppIcons.Ticket) {
                NeuTextField(orderId, { orderId = it.filter(Char::isDigit) }, label = "Número de pedido", keyboardType = KeyboardType.Number, maxLength = 12)
                NeuTextField(code, { code = it.uppercase().filter(Char::isLetterOrDigit) }, label = "Código de recogida",
                    capitalization = KeyboardCapitalization.Characters, maxLength = 12)
                NeuButton(
                    "Confirmar entrega",
                    { vm.confirm(ConfirmPickupRequest(orderId = orderId, code = code)) },
                    Modifier.fillMaxWidth(),
                    variant = ButtonVariant.Secondary,
                    enabled = orderId.isNotBlank() && code.length >= 6,
                    loading = vm.working
                )
            }
            vm.lastDelivered?.let { o ->
                NeuSection("Entregado", icon = AppIcons.DoneAll) {
                    KeyValueRow("Pedido", "#${o.id}")
                    o.client?.let { KeyValueRow("Cliente", it.fullName) }
                    Text(o.products.orEmpty().joinToString(", ") { "${it.product?.name ?: "Producto"} ×${it.quantity ?: 0}" },
                        style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                    NeuButton("Ver pedido", { navController.navigate(OrdersScreen.detail.pass(o.id, true)) },
                        variant = ButtonVariant.Ghost, size = ButtonSize.Small)
                }
            }
        }
    }
}

// admin: tiendas y puntos donde el cliente puede recoger
@Composable
fun PickupPointsScreen(navController: NavHostController, vm: PickupViewModel = hiltViewModel()) {
    val messenger = LocalAppMessenger.current
    LaunchedEffect(Unit) {
        vm.loadPoints()
        vm.messages.collect { (t, e) -> messenger.show(t, if (e) MessageType.Error else MessageType.Success) }
    }
    // ubicación elegida en el formulario de dirección (mismo mapa y departamentos que la dirección de envío)
    val handle = remember { navController.currentBackStackEntry?.savedStateHandle }
    val pickedFlow = remember(handle) { handle?.getStateFlow<String?>(PICKED_LOCATION_KEY, null) ?: kotlinx.coroutines.flow.MutableStateFlow<String?>(null) }
    val pickedJson by pickedFlow.collectAsState()
    LaunchedEffect(pickedJson) {
        val json = pickedJson ?: return@LaunchedEffect
        handle?.remove<String>(PICKED_LOCATION_KEY)
        val a = runCatching { Address.fromJson(json) }.getOrNull() ?: return@LaunchedEffect
        val current = vm.editing ?: PickupPoint()
        vm.editing = current.copy(
            address = a.address,
            city = listOfNotNull(a.municipality, a.department).joinToString(", ").ifBlank { current.city },
            lat = a.latitude ?: current.lat,
            lng = a.longitude ?: current.lng
        )
    }
    Scaffold(
        containerColor = AppTheme.colors.screen,
        topBar = {
            com.dogo.klotinecommercemvvm.presentation.components.NeuTopBar(
                title = "Puntos de recogida",
                onBack = { navController.popBackStack() },
                actions = { NeuIconButton(Icons.Default.Add, "Nuevo punto", { vm.editing = PickupPoint() }, tint = AppTheme.colors.primary) }
            )
        }
    ) { padding ->
        ResourceView(
            resource = vm.points,
            paddingValues = padding,
            emptyMessage = "Agrega una tienda o punto para ofrecer recogida sin costo de envío.",
            emptyIcon = AppIcons.Store,
            onRetry = { vm.loadPoints() }
        ) { list ->
            LazyColumn(
                Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(horizontal = Spacing.screenH, vertical = Spacing.md),
                verticalArrangement = Arrangement.spacedBy(Spacing.md)
            ) {
                itemsIndexed(list, key = { _, it -> it.id ?: it.name.hashCode().toLong() }) { i, p ->
                    NeuListRow(
                        title = p.name,
                        subtitle = listOfNotNull(p.address, p.city, p.schedule).joinToString(" · "),
                        icon = AppIcons.Store,
                        tone = if (p.active) Tone.Brand else Tone.Neutral,
                        modifier = Modifier.animateItem().enterStagger(i),
                        onClick = { vm.editing = p },
                        trailing = { if (!p.active) StatusBadge("Inactivo", Tone.Neutral) }
                    )
                }
            }
        }
    }
    vm.editing?.let { point ->
        PointSheet(point, vm) { draft ->
            // se guarda lo escrito antes de ir al mapa para no perderlo
            vm.editing = draft
            val prefill = draft.address.takeIf { it.isNotBlank() }?.let {
                Address(address = it, latitude = draft.lat, longitude = draft.lng).toJson()
            }
            navController.navigate(PostSaleScreen.pickupLocation(prefill))
        }
    }
}

@Composable
private fun PointSheet(initial: PickupPoint, vm: PickupViewModel, onPickLocation: (PickupPoint) -> Unit) {
    // la ubicación (dirección, ciudad y coordenadas) viene del formulario de dirección; aquí solo se muestra
    var name by rememberSaveable(initial) { mutableStateOf(initial.name) }
    var schedule by rememberSaveable(initial) { mutableStateOf(initial.schedule.orEmpty()) }
    var phone by rememberSaveable(initial) { mutableStateOf(initial.phone.orEmpty()) }
    var instructions by rememberSaveable(initial) { mutableStateOf(initial.instructions.orEmpty()) }
    var active by rememberSaveable(initial) { mutableStateOf(initial.active) }
    val c = AppTheme.colors
    val hasLocation = initial.address.isNotBlank() && initial.lat != null && initial.lng != null
    val valid = name.trim().length >= 2 && initial.address.trim().length >= 5
    fun draft() = initial.copy(
        name = name.trim(), schedule = schedule.trim().ifBlank { null }, phone = phone.trim().ifBlank { null },
        instructions = instructions.trim().ifBlank { null }, active = active
    )
    NeuSheet(onDismiss = { if (!vm.working) vm.editing = null }, title = if (initial.id == null) "Nuevo punto" else "Editar punto") {
        Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
            NeuTextField(name, { name = it }, label = "Nombre", capitalization = KeyboardCapitalization.Words, maxLength = 120)
            Text("Ubicación", style = MaterialTheme.typography.labelLarge, color = c.textSecondary, modifier = Modifier.padding(start = 6.dp))
            NeuSurface(Modifier.fillMaxWidth(), shape = Radius.md, depth = NeuDepth.Sunken, onClick = { onPickLocation(draft()) }) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(Icons.Default.Place, null, tint = if (hasLocation) c.primary else c.textTertiary)
                    Column(Modifier.weight(1f)) {
                        Text(initial.address.ifBlank { "Elige la dirección en el mapa" }, style = MaterialTheme.typography.bodyLarge,
                            color = if (initial.address.isBlank()) c.textTertiary else c.textPrimary)
                        initial.city?.takeIf { it.isNotBlank() }?.let {
                            Text(it, style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                        }
                    }
                    Text(if (initial.address.isBlank()) "Elegir" else "Cambiar", style = MaterialTheme.typography.labelLarge, color = c.primary)
                }
            }
            NeuTextField(schedule, { schedule = it }, label = "Horario", placeholder = "Lun a sáb 9:00 a. m. – 6:00 p. m.", maxLength = 255)
            NeuTextField(phone, { phone = it.filter { ch -> ch.isDigit() || ch == '+' || ch == ' ' } }, label = "Teléfono", keyboardType = KeyboardType.Phone, maxLength = 30)
            NeuTextField(instructions, { instructions = it }, label = "Indicaciones (opcional)", singleLine = false, minLines = 2, maxLength = 500,
                capitalization = KeyboardCapitalization.Sentences)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Disponible para los clientes", style = MaterialTheme.typography.titleSmall, color = c.textPrimary, modifier = Modifier.weight(1f))
                NeuSwitch(active, { active = it }, contentDescription = "Punto activo")
            }
            NeuButton(
                "Guardar",
                {
                    vm.save(draft())
                },
                Modifier.fillMaxWidth(),
                size = ButtonSize.Large,
                enabled = valid,
                loading = vm.working
            )
        }
    }
}
