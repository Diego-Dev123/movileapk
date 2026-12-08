package com.dogo.klotinecommercemvvm.presentation.screens.admin.reviews

import com.dogo.klotinecommercemvvm.ui.theme.Spacing
import com.dogo.klotinecommercemvvm.presentation.components.AppIcons
import com.dogo.klotinecommercemvvm.presentation.components.Tone
import com.dogo.klotinecommercemvvm.presentation.components.StatusBadge
import com.dogo.klotinecommercemvvm.presentation.components.NeuTextField
import com.dogo.klotinecommercemvvm.presentation.components.NeuDialog
import com.dogo.klotinecommercemvvm.presentation.components.ButtonSize
import com.dogo.klotinecommercemvvm.presentation.components.ButtonVariant
import com.dogo.klotinecommercemvvm.presentation.components.NeuButton
import com.dogo.klotinecommercemvvm.presentation.components.NeuTopBar
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavHostController
import com.dogo.klotinecommercemvvm.domain.model.Review
import com.dogo.klotinecommercemvvm.domain.useCase.engagement.EngagementUseCases
import com.dogo.klotinecommercemvvm.domain.util.Resource
import com.dogo.klotinecommercemvvm.presentation.components.DefaultTopBar
import com.dogo.klotinecommercemvvm.presentation.components.LocalAppMessenger
import com.dogo.klotinecommercemvvm.presentation.components.MessageType
import com.dogo.klotinecommercemvvm.presentation.components.NeuCard
import com.dogo.klotinecommercemvvm.presentation.components.ResourceView
import com.dogo.klotinecommercemvvm.presentation.components.Stars
import com.dogo.klotinecommercemvvm.presentation.screens.orders.components.formatOrderDate
import com.dogo.klotinecommercemvvm.ui.theme.AppTheme
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AdminReviewsViewModel @Inject constructor(private val engagement: EngagementUseCases) : ViewModel() {
    var reviews by mutableStateOf<Resource<List<Review>>?>(null)
        private set
    var replying by mutableStateOf<Review?>(null)
    private val _messages = Channel<Pair<String, Boolean>>(Channel.BUFFERED)
    val messages = _messages.receiveAsFlow()

    init { load() }

    fun load() = viewModelScope.launch { reviews = Resource.Loading; reviews = engagement.adminReviews() }

    private fun replace(updated: Review) {
        (reviews as? Resource.Success)?.let { r -> reviews = Resource.Success(r.data.map { if (it.id == updated.id) updated else it }) }
    }

    fun toggleHidden(r: Review) = viewModelScope.launch {
        when (val res = engagement.setHidden(r.id, !r.commentHidden)) {
            is Resource.Success -> { replace(res.data); _messages.send((if (res.data.commentHidden) "Comentario ocultado" else "Comentario visible") to true) }
            is Resource.Failure -> _messages.send(res.message to false)
            else -> Unit
        }
    }

    fun reply(r: Review, text: String) = viewModelScope.launch {
        when (val res = engagement.reply(r.id, text)) {
            is Resource.Success -> { replace(res.data); replying = null; _messages.send("Respuesta publicada" to true) }
            is Resource.Failure -> _messages.send(res.message to false)
            else -> Unit
        }
    }
}

// moderación: ocultar comentarios ofensivos y responder; la calificación no se puede alterar
@Composable
fun AdminReviewsScreen(navController: NavHostController, vm: AdminReviewsViewModel = hiltViewModel()) {
    val messenger = LocalAppMessenger.current
    LaunchedEffect(Unit) { vm.messages.collect { (m, ok) -> messenger.show(m, if (ok) MessageType.Success else MessageType.Error) } }
    Scaffold(
        containerColor = AppTheme.colors.screen,
        topBar = { NeuTopBar(title = "Reseñas", subtitle = "Moderación y respuestas", onBack = { navController.popBackStack() }) }
    ) { padding ->
        ResourceView(vm.reviews, padding, "Aún no hay reseñas", { vm.load() }) { list ->
            LazyColumn(contentPadding = PaddingValues(20.dp).let { PaddingValues(start = 20.dp, end = 20.dp,
                top = padding.calculateTopPadding() + 12.dp, bottom = 20.dp) }, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(list, key = { it.id }) { r ->
                    val colors = AppTheme.colors
                    NeuCard(Modifier.fillMaxWidth()) {
                        Text(r.productName ?: "", fontWeight = FontWeight.Bold, color = colors.textPrimary)
                        Row { Stars(r.rating.toDouble(), 14); Text("  ${r.userName} · ${formatOrderDate(r.createdAt)}", fontSize = 12.sp, color = colors.textSecondary) }
                        r.comment?.let { Text(it, color = if (r.commentHidden) colors.textSecondary else colors.textPrimary) }
                        if (r.commentHidden) StatusBadge("Oculto para otros clientes", Tone.Warning)
                        r.adminReply?.let { Text("Tu respuesta: $it", fontSize = 13.sp, color = colors.textSecondary) }
                        Row(Modifier.padding(top = Spacing.sm), horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                            if (r.comment != null) NeuButton(if (r.commentHidden) "Mostrar" else "Ocultar", { vm.toggleHidden(r) },
                                variant = ButtonVariant.Secondary, size = ButtonSize.Small)
                            NeuButton(if (r.adminReply == null) "Responder" else "Editar respuesta", { vm.replying = r },
                                variant = ButtonVariant.Secondary, size = ButtonSize.Small, icon = AppIcons.Chat)
                        }
                    }
                }
            }
        }
    }
    vm.replying?.let { r ->
        var text by remember(r.id) { mutableStateOf(r.adminReply ?: "") }
        NeuDialog(
            onDismiss = { vm.replying = null },
            title = "Responder a ${r.userName}",
            icon = AppIcons.Chat,
            confirmText = if (text.isBlank() && r.adminReply != null) "Borrar respuesta" else "Publicar",
            onConfirm = { vm.reply(r, text.trim()) },
            confirmEnabled = text.isNotBlank() || r.adminReply != null
        ) {
            NeuTextField(text, { text = it.take(1000) }, label = "Respuesta pública", singleLine = false, minLines = 3,
                supportingText = "Déjala vacía para borrar tu respuesta", maxLength = 1000)
        }
    }
}
