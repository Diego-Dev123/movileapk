package com.dogo.klotinecommercemvvm.presentation.screens.postsale.support

import com.dogo.klotinecommercemvvm.core.ImageVariant

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import com.dogo.klotinecommercemvvm.presentation.components.NeuTextAction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.dogo.klotinecommercemvvm.domain.model.SupportMessage
import com.dogo.klotinecommercemvvm.domain.util.Resource
import com.dogo.klotinecommercemvvm.presentation.components.AppAsyncImage
import com.dogo.klotinecommercemvvm.presentation.components.AppIcons
import com.dogo.klotinecommercemvvm.presentation.components.EmptyStateView
import com.dogo.klotinecommercemvvm.presentation.components.ErrorStateView
import com.dogo.klotinecommercemvvm.presentation.components.LocalAppMessenger
import com.dogo.klotinecommercemvvm.presentation.components.MessageType
import com.dogo.klotinecommercemvvm.presentation.components.NeuIconButton
import com.dogo.klotinecommercemvvm.presentation.components.NeuTextField
import com.dogo.klotinecommercemvvm.presentation.components.NeuTopBar
import com.dogo.klotinecommercemvvm.presentation.components.SkeletonDetail
import com.dogo.klotinecommercemvvm.presentation.components.StatusBadge
import com.dogo.klotinecommercemvvm.presentation.components.Tone
import com.dogo.klotinecommercemvvm.presentation.navigation.screen.orders.OrdersScreen
import com.dogo.klotinecommercemvvm.presentation.navigation.screen.postsale.PostSaleScreen
import com.dogo.klotinecommercemvvm.presentation.screens.orders.components.formatOrderDate
import com.dogo.klotinecommercemvvm.ui.theme.AppTheme
import com.dogo.klotinecommercemvvm.ui.theme.Motion
import com.dogo.klotinecommercemvvm.ui.theme.NeuDepth
import com.dogo.klotinecommercemvvm.ui.theme.Spacing
import com.dogo.klotinecommercemvvm.ui.theme.neumorphic

@Composable
fun SupportChatScreen(navController: NavHostController, vm: SupportChatViewModel = hiltViewModel()) {
    val messenger = LocalAppMessenger.current
    LaunchedEffect(Unit) { vm.errors.collect { messenger.show(it, MessageType.Error) } }
    val connected by vm.connected.collectAsState()
    val c = AppTheme.colors
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri -> uri?.let(vm::sendImage) }

    Scaffold(
        containerColor = c.screen,
        contentWindowInsets = WindowInsets(0),
        topBar = {
            NeuTopBar(
                title = vm.title,
                subtitle = when {
                    vm.otherTyping -> "Escribiendo…"
                    !connected -> "Conectando…"
                    vm.admin -> "Conversación con el cliente"
                    else -> "Te respondemos en horario de atención"
                },
                onBack = { navController.popBackStack() }
            )
        },
        bottomBar = {
            Composer(
                vm = vm,
                onPickImage = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }
            )
        }
    ) { padding ->
        when (val s = vm.state) {
            null, Resource.Loading -> SkeletonDetail(paddingValues = padding)
            is Resource.Failure -> ErrorStateView(s.message, onRetry = { vm.load() }, paddingValues = padding)
            is Resource.Success -> if (vm.messages.isEmpty()) {
                EmptyStateView(
                    title = "¿En qué te ayudamos?",
                    message = "Escríbenos sobre un pedido, una devolución o cualquier duda. Puedes adjuntar fotos.",
                    icon = AppIcons.Chat,
                    paddingValues = padding
                )
            } else MessageList(padding, vm, navController)
        }
    }
}

@Composable
private fun MessageList(padding: PaddingValues, vm: SupportChatViewModel, navController: NavHostController) {
    val list = rememberLazyListState()
    // lista invertida: el índice 0 es el mensaje más nuevo y la vista se queda abajo sola
    val ordered = remember(vm.messages.size, vm.messages.lastOrNull()) { vm.messages.asReversed().toList() }
    val nearTop by remember { derivedStateOf { list.layoutInfo.visibleItemsInfo.lastOrNull()?.index?.let { it >= ordered.size - 3 } == true } }
    LaunchedEffect(nearTop) { if (nearTop) vm.loadOlder() }
    LaunchedEffect(vm.messages.lastOrNull()?.id) { if (list.firstVisibleItemIndex <= 2) list.animateScrollToItem(0) }

    LazyColumn(
        state = list,
        reverseLayout = true,
        modifier = Modifier.fillMaxSize().padding(padding),
        contentPadding = PaddingValues(horizontal = Spacing.screenH, vertical = Spacing.md),
        verticalArrangement = Arrangement.spacedBy(Spacing.sm)
    ) {
        if (vm.otherTyping) item(key = "typing") { TypingBubble(Modifier.animateItem()) }
        items(ordered, key = { it.id }) { m ->
            Bubble(
                m = m,
                mine = vm.isMine(m),
                modifier = Modifier.animateItem(),
                onOpenOrder = { id -> navController.navigate(OrdersScreen.detail.pass(id, vm.admin)) },
                onOpenReturn = { id -> navController.navigate(PostSaleScreen.returnDetail(id)) }
            )
        }
        if (vm.loadingOlder) item(key = "older") {
            Box(Modifier.fillMaxWidth().padding(Spacing.md), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(Modifier.size(22.dp), color = AppTheme.colors.primary, strokeWidth = 2.dp)
            }
        }
    }
}

@Composable
private fun Bubble(m: SupportMessage, mine: Boolean, modifier: Modifier, onOpenOrder: (Long) -> Unit, onOpenReturn: (Long) -> Unit) {
    val c = AppTheme.colors
    if (m.system) {
        Column(modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                m.body.orEmpty(),
                modifier = Modifier
                    .widthIn(max = 320.dp)
                    .neumorphic(c, RoundedCornerShape(14.dp), NeuDepth.Inset(2.dp))
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                style = MaterialTheme.typography.bodySmall,
                color = c.textSecondary,
                textAlign = TextAlign.Center
            )
            m.returnId?.let { id -> NeuTextAction("Ver devolución #$id", { onOpenReturn(id) }) }
        }
        return
    }
    val shape = RoundedCornerShape(
        topStart = 18.dp, topEnd = 18.dp,
        bottomStart = if (mine) 18.dp else 6.dp,
        bottomEnd = if (mine) 6.dp else 18.dp
    )
    Row(modifier.fillMaxWidth(), horizontalArrangement = if (mine) Arrangement.End else Arrangement.Start) {
        Column(
            Modifier
                .widthIn(max = 300.dp)
                .neumorphic(c, shape, NeuDepth.Low, if (mine) c.primary else c.card)
                .clip(shape)
                .padding(if (m.image != null) 6.dp else 12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            m.orderId?.let { id ->
                Row(
                    Modifier.clip(RoundedCornerShape(50)).clickable { onOpenOrder(id) }.padding(end = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    StatusBadge("Pedido #$id", if (mine) Tone.Neutral else Tone.Brand, icon = AppIcons.Package)
                    Text("Ver", style = MaterialTheme.typography.labelMedium, color = if (mine) c.onPrimary else c.primary)
                }
            }
            m.image?.let {
                AppAsyncImage(
                    variant = ImageVariant.Large,
                    model = it,
                    contentDescription = "Imagen enviada",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(220.dp).clip(RoundedCornerShape(14.dp))
                )
            }
            m.body?.takeIf { it.isNotBlank() }?.let {
                Text(
                    it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (mine) c.onPrimary else c.textPrimary,
                    modifier = Modifier.padding(horizontal = if (m.image != null) 6.dp else 0.dp)
                )
            }
            Text(
                formatOrderDate(m.createdAt).substringAfter(' ', formatOrderDate(m.createdAt)) +
                        if (mine) (if (m.readAt != null) " · Leído" else " · Enviado") else "",
                style = MaterialTheme.typography.labelSmall,
                color = if (mine) c.onPrimary.copy(alpha = 0.75f) else c.textTertiary,
                modifier = Modifier.align(Alignment.End).padding(horizontal = if (m.image != null) 6.dp else 0.dp)
            )
        }
    }
}

@Composable
private fun TypingBubble(modifier: Modifier) {
    val c = AppTheme.colors
    Row(modifier.fillMaxWidth()) {
        Row(
            Modifier.neumorphic(c, RoundedCornerShape(18.dp), NeuDepth.Low).padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            repeat(3) { Box(Modifier.size(7.dp).clip(CircleShape).background(c.textTertiary)) }
        }
    }
}

@Composable
private fun Composer(vm: SupportChatViewModel, onPickImage: () -> Unit) {
    val c = AppTheme.colors
    Column(
        Modifier
            .fillMaxWidth()
            .background(c.screen)
            .windowInsetsPadding(WindowInsets.ime.union(WindowInsets.navigationBars))
            .padding(horizontal = Spacing.lg, vertical = Spacing.sm),
        verticalArrangement = Arrangement.spacedBy(Spacing.sm)
    ) {
        AnimatedVisibility(
            visible = vm.orderRef != null,
            enter = fadeIn(Motion.enter()) + slideInVertically(Motion.enter()) { it / 2 },
            exit = fadeOut(Motion.exit())
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                StatusBadge("Sobre el pedido #${vm.orderRef ?: 0}", Tone.Brand, icon = AppIcons.Package)
                NeuIconButton(Icons.Default.Close, "Quitar pedido", vm::clearOrderRef, size = 30.dp, depth = NeuDepth.Flat)
            }
        }
        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            NeuIconButton(AppIcons.Photo, "Adjuntar imagen", onPickImage, size = 48.dp, enabled = !vm.sending && vm.conversationId != null)
            NeuTextField(
                value = vm.draft,
                onValueChange = vm::onDraftChange,
                modifier = Modifier.weight(1f),
                placeholder = "Escribe un mensaje",
                singleLine = false,
                maxLines = 5,
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = androidx.compose.ui.text.input.ImeAction.Default
            )
            NeuIconButton(
                Icons.AutoMirrored.Filled.Send,
                "Enviar",
                vm::send,
                size = 48.dp,
                tint = c.onPrimary,
                container = c.primary,
                enabled = vm.draft.isNotBlank() && !vm.sending && vm.conversationId != null
            )
        }
    }
}
