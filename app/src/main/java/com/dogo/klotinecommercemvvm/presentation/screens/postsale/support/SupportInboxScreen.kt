package com.dogo.klotinecommercemvvm.presentation.screens.postsale.support

import com.dogo.klotinecommercemvvm.core.ImageVariant

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavHostController
import com.dogo.klotinecommercemvvm.data.dataSource.remote.socket.SupportSocket
import com.dogo.klotinecommercemvvm.domain.model.SupportConversation
import com.dogo.klotinecommercemvvm.domain.useCase.postsale.PostSaleUseCases
import com.dogo.klotinecommercemvvm.domain.util.Resource
import com.dogo.klotinecommercemvvm.notification.SupportBadges
import com.dogo.klotinecommercemvvm.presentation.components.AppAsyncImage
import com.dogo.klotinecommercemvvm.presentation.components.AppIcons
import com.dogo.klotinecommercemvvm.presentation.components.CountBadge
import com.dogo.klotinecommercemvvm.presentation.components.DefaultTopBar
import com.dogo.klotinecommercemvvm.presentation.components.NeuSurface
import com.dogo.klotinecommercemvvm.presentation.components.ResourceView
import com.dogo.klotinecommercemvvm.presentation.components.enterStagger
import com.dogo.klotinecommercemvvm.presentation.navigation.screen.postsale.PostSaleScreen
import com.dogo.klotinecommercemvvm.presentation.screens.orders.components.formatOrderDate
import com.dogo.klotinecommercemvvm.ui.theme.AppTheme
import com.dogo.klotinecommercemvvm.ui.theme.NeuDepth
import com.dogo.klotinecommercemvvm.ui.theme.Radius
import com.dogo.klotinecommercemvvm.ui.theme.Spacing
import com.dogo.klotinecommercemvvm.ui.theme.neumorphic
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SupportInboxViewModel @Inject constructor(
    private val postSale: PostSaleUseCases,
    private val socket: SupportSocket
) : ViewModel() {
    var inbox by mutableStateOf<Resource<List<SupportConversation>>?>(null)
        private set

    init {
        socket.acquire()
        load()
        // un mensaje nuevo reordena la bandeja sin recargar la pantalla
        viewModelScope.launch {
            socket.events.collect { e -> if (e.type == "message" || e.type == "read") load(silent = true) }
        }
    }

    fun load(silent: Boolean = false) = viewModelScope.launch {
        if (!silent || inbox !is Resource.Success) inbox = Resource.Loading
        val r = postSale.inbox()
        if (r is Resource.Success || inbox !is Resource.Success) inbox = r
        (r as? Resource.Success)?.let { SupportBadges.set(it.data.sumOf { c -> c.unread }) }
    }

    override fun onCleared() {
        socket.release()
    }
}

@Composable
fun SupportInboxScreen(navController: NavHostController, vm: SupportInboxViewModel = hiltViewModel()) {
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(lifecycle) {
        var first = true
        val observer = LifecycleEventObserver { _, e -> if (e == Lifecycle.Event.ON_RESUME) { if (first) first = false else vm.load(silent = true) } }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }
    Scaffold(
        containerColor = AppTheme.colors.screen,
        topBar = { DefaultTopBar("Mensajes de clientes", upAvailable = true, navController = navController) }
    ) { padding ->
        ResourceView(
            resource = vm.inbox,
            paddingValues = padding,
            emptyMessage = "Cuando un cliente escriba, su conversación aparecerá aquí.",
            emptyIcon = AppIcons.Chat,
            onRetry = { vm.load() }
        ) { conversations ->
            LazyColumn(
                Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(horizontal = Spacing.screenH, vertical = Spacing.md),
                verticalArrangement = Arrangement.spacedBy(Spacing.md)
            ) {
                itemsIndexed(conversations, key = { _, it -> it.id }) { i, conv ->
                    ConversationRow(conv, Modifier.animateItem().enterStagger(i)) {
                        navController.navigate(PostSaleScreen.support(conversation = conv.id, name = conv.userName.orEmpty()))
                    }
                }
            }
        }
    }
}

@Composable
private fun ConversationRow(conv: SupportConversation, modifier: Modifier, onClick: () -> Unit) {
    val c = AppTheme.colors
    NeuSurface(modifier.fillMaxWidth(), shape = Radius.md, depth = NeuDepth.Low, onClick = onClick) {
        Row(Modifier.padding(Spacing.md), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
            Box {
                Box(Modifier.size(48.dp).neumorphic(c, CircleShape, NeuDepth.Inset(2.dp)).padding(3.dp)) {
                    if (conv.userImage != null) {
                        AppAsyncImage(conv.userImage, null, Modifier.fillMaxSize().clip(CircleShape), contentScale = ContentScale.Crop, variant = ImageVariant.Small)
                    } else {
                        Box(Modifier.fillMaxSize().clip(CircleShape).background(c.primarySoft), contentAlignment = Alignment.Center) {
                            Text(conv.userName?.take(1)?.uppercase() ?: "?", style = MaterialTheme.typography.titleMedium, color = c.onPrimarySoft)
                        }
                    }
                }
                if (conv.online) {
                    Box(Modifier.align(Alignment.BottomEnd).size(13.dp).clip(CircleShape).background(c.screen).padding(2.dp).clip(CircleShape).background(c.success))
                }
            }
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        conv.userName ?: "Cliente",
                        style = MaterialTheme.typography.titleSmall,
                        color = c.textPrimary,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(formatOrderDate(conv.lastMessageAt), style = MaterialTheme.typography.labelSmall, color = c.textTertiary)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        conv.lastMessage ?: "Sin mensajes",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (conv.unread > 0) c.textPrimary else c.textSecondary,
                        fontWeight = if (conv.unread > 0) FontWeight.SemiBold else FontWeight.Normal,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (conv.unread > 0) CountBadge(conv.unread)
                }
            }
        }
    }
}
