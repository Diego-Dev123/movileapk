package com.dogo.klotinecommercemvvm.presentation.screens.postsale.launches

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavHostController
import com.dogo.klotinecommercemvvm.domain.model.Product
import com.dogo.klotinecommercemvvm.domain.useCase.postsale.PostSaleUseCases
import com.dogo.klotinecommercemvvm.domain.util.Resource
import com.dogo.klotinecommercemvvm.presentation.components.AppAsyncImage
import com.dogo.klotinecommercemvvm.presentation.components.AppIcons
import com.dogo.klotinecommercemvvm.presentation.components.ButtonSize
import com.dogo.klotinecommercemvvm.presentation.components.ButtonVariant
import com.dogo.klotinecommercemvvm.presentation.components.DefaultTopBar
import com.dogo.klotinecommercemvvm.presentation.components.LocalAppMessenger
import com.dogo.klotinecommercemvvm.presentation.components.MessageType
import com.dogo.klotinecommercemvvm.presentation.components.NeuButton
import com.dogo.klotinecommercemvvm.presentation.components.NeuSurface
import com.dogo.klotinecommercemvvm.presentation.components.ResourceView
import com.dogo.klotinecommercemvvm.presentation.components.StatusBadge
import com.dogo.klotinecommercemvvm.presentation.components.Tone
import com.dogo.klotinecommercemvvm.presentation.components.enterStagger
import com.dogo.klotinecommercemvvm.presentation.navigation.screen.client.ClientProductScreen
import com.dogo.klotinecommercemvvm.presentation.util.formatCountdown
import com.dogo.klotinecommercemvvm.presentation.util.formatPrice
import com.dogo.klotinecommercemvvm.presentation.util.formatShortDateTime
import com.dogo.klotinecommercemvvm.presentation.util.parseServerDate
import com.dogo.klotinecommercemvvm.ui.theme.AppTheme
import com.dogo.klotinecommercemvvm.ui.theme.Motion
import com.dogo.klotinecommercemvvm.ui.theme.NeuDepth
import com.dogo.klotinecommercemvvm.ui.theme.Radius
import com.dogo.klotinecommercemvvm.ui.theme.Spacing
import com.dogo.klotinecommercemvvm.ui.theme.neumorphic
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LaunchesViewModel @Inject constructor(private val postSale: PostSaleUseCases) : ViewModel() {
    var launches by mutableStateOf<Resource<List<Product>>?>(null)
        private set
    // ids con recordatorio activo y los que se están guardando
    val reminders = mutableStateMapOf<Long, Boolean>()
    val pending = mutableStateMapOf<Long, Boolean>()
    private val _errors = Channel<String>(Channel.BUFFERED)
    val errors = _errors.receiveAsFlow()

    init { load() }

    fun load() = viewModelScope.launch {
        launches = Resource.Loading
        val r = postSale.launches()
        (postSale.reminders() as? Resource.Success)?.data?.forEach { reminders[it] = true }
        launches = r
    }

    // optimista: el interruptor responde al instante y se revierte si falla
    fun toggleReminder(product: Product) = viewModelScope.launch {
        val id = product.id?.toLongOrNull() ?: return@launch
        if (pending[id] == true) return@launch
        val on = reminders[id] != true
        reminders[id] = on
        pending[id] = true
        val r = postSale.setReminder(product.id, on)
        pending.remove(id)
        if (r is Resource.Failure) {
            reminders[id] = !on
            _errors.send(r.message)
        }
    }
}

@Composable
fun LaunchesScreen(navController: NavHostController, vm: LaunchesViewModel = hiltViewModel()) {
    val messenger = LocalAppMessenger.current
    LaunchedEffect(Unit) { vm.errors.collect { messenger.show(it, MessageType.Error) } }
    // un solo reloj para toda la lista; se detiene al salir de la pantalla
    val now by produceState(System.currentTimeMillis()) {
        while (true) {
            delay(1000)
            value = System.currentTimeMillis()
        }
    }
    Scaffold(
        containerColor = AppTheme.colors.screen,
        topBar = { DefaultTopBar("Lanzamientos", upAvailable = true, navController = navController) }
    ) { padding ->
        ResourceView(
            resource = vm.launches,
            paddingValues = padding,
            emptyMessage = "No hay lanzamientos ni preventas por ahora. Vuelve pronto.",
            emptyIcon = AppIcons.Launch,
            imageOnSide = false,
            onRetry = { vm.load() }
        ) { list ->
            LazyColumn(
                Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(horizontal = Spacing.screenH, vertical = Spacing.md),
                verticalArrangement = Arrangement.spacedBy(Spacing.lg)
            ) {
                itemsIndexed(list, key = { _, p -> p.id ?: p.name }) { i, p ->
                    val id = p.id?.toLongOrNull()
                    LaunchCard(
                        product = p,
                        now = now,
                        reminder = id != null && vm.reminders[id] == true,
                        saving = id != null && vm.pending[id] == true,
                        modifier = Modifier.animateItem().enterStagger(i),
                        onReminder = { vm.toggleReminder(p) },
                        onOpen = { navController.navigate(ClientProductScreen.ProductDetail.passProduct(p.toJson())) }
                    )
                }
            }
        }
    }
}

@Composable
private fun LaunchCard(
    product: Product,
    now: Long,
    reminder: Boolean,
    saving: Boolean,
    modifier: Modifier,
    onReminder: () -> Unit,
    onOpen: () -> Unit
) {
    val c = AppTheme.colors
    val launchAt = parseServerDate(product.launchAt)
    val presaleStart = parseServerDate(product.presaleStartAt)
    val presaleEnd = parseServerDate(product.presaleEndAt)
    val inPresale = product.isPresale
    // a qué fecha cuenta: fin de preventa, inicio de preventa o lanzamiento
    val (target, label) = when {
        inPresale && presaleEnd != null -> presaleEnd to "La preventa termina en"
        presaleStart != null && presaleStart > now -> presaleStart to "La preventa abre en"
        launchAt != null -> launchAt to "Disponible en"
        else -> null to null
    }
    NeuSurface(modifier.fillMaxWidth(), shape = Radius.lg, depth = NeuDepth.Medium, onClick = if (inPresale) onOpen else null) {
        Column(Modifier.padding(Spacing.md), verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
            Box(Modifier.fillMaxWidth().aspectRatio(16f / 9f).neumorphic(c, Radius.md, NeuDepth.Inset(3.dp)).padding(4.dp)) {
                AppAsyncImage(product.image1, null, Modifier.fillMaxSize().clip(RoundedCornerShape(14.dp)), contentScale = ContentScale.Crop)
                StatusBadge(
                    if (inPresale) "Preventa" else "Próximamente",
                    if (inPresale) Tone.Accent else Tone.Brand,
                    Modifier.align(Alignment.TopStart).padding(8.dp),
                    icon = AppIcons.Launch
                )
            }
            Column(Modifier.padding(horizontal = Spacing.xs), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                Text(product.name, style = MaterialTheme.typography.titleMedium, color = c.textPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    Text(formatPrice(product.salePrice),
                        style = MaterialTheme.typography.titleLarge, color = c.primary)
                    if (product.salePrice < product.listPrice) {
                        Text(formatPrice(product.listPrice), style = MaterialTheme.typography.bodySmall, color = c.textTertiary,
                            textDecoration = TextDecoration.LineThrough)
                    }
                }
                if (inPresale) {
                    product.presaleLeft?.let { Text("Quedan $it unidades de preventa", style = MaterialTheme.typography.bodySmall, color = c.warning) }
                    parseServerDate(product.presaleShipsAt)?.let {
                        Text("Despacho estimado: ${formatShortDateTime(it)}", style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                    }
                }
            }
            if (target != null && label != null) Countdown(label, target - now)
            if (inPresale) {
                NeuButton("Comprar en preventa", onOpen, Modifier.fillMaxWidth(), icon = AppIcons.Launch)
            } else {
                NeuButton(
                    if (reminder) "Te avisaremos" else "Recordarme",
                    onReminder,
                    Modifier.fillMaxWidth(),
                    variant = if (reminder) ButtonVariant.Secondary else ButtonVariant.Primary,
                    size = ButtonSize.Medium,
                    icon = AppIcons.Timer,
                    loading = saving
                )
            }
        }
    }
}

@Composable
private fun Countdown(label: String, remaining: Long) {
    val c = AppTheme.colors
    Row(
        Modifier.fillMaxWidth().neumorphic(c, Radius.md, NeuDepth.Inset(3.dp)).padding(horizontal = Spacing.lg, vertical = Spacing.md),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.labelLarge, color = c.textSecondary, modifier = Modifier.weight(1f))
        // solo cambia el texto: sin animación por segundo (se vería nervioso)
        AnimatedContent(
            targetState = remaining <= 0,
            transitionSpec = { fadeIn(Motion.enter()) togetherWith fadeOut(Motion.exit()) },
            label = "countdown"
        ) { done ->
            Text(
                if (done) "¡Ya está aquí!" else formatCountdown(remaining),
                style = MaterialTheme.typography.titleMedium.copy(fontFamily = FontFamily.Monospace),
                color = c.textPrimary
            )
        }
    }
}
