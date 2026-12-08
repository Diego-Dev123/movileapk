package com.dogo.klotinecommercemvvm.presentation.screens.admin.users

import com.dogo.klotinecommercemvvm.core.ImageVariant

import androidx.compose.runtime.remember
import com.dogo.klotinecommercemvvm.ui.theme.Spacing
import com.dogo.klotinecommercemvvm.presentation.components.AppIcons
import com.dogo.klotinecommercemvvm.presentation.components.StatusBadge
import com.dogo.klotinecommercemvvm.presentation.components.Tone
import com.dogo.klotinecommercemvvm.presentation.components.NeuDialog
import com.dogo.klotinecommercemvvm.presentation.components.KeyValueRow
import com.dogo.klotinecommercemvvm.presentation.components.ButtonVariant
import com.dogo.klotinecommercemvvm.presentation.components.NeuButton
import com.dogo.klotinecommercemvvm.presentation.components.NeuSheet
import com.dogo.klotinecommercemvvm.presentation.components.NeuChip
import com.dogo.klotinecommercemvvm.presentation.components.NeuSearchField
import com.dogo.klotinecommercemvvm.presentation.components.NeuTopBar
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavHostController
import com.dogo.klotinecommercemvvm.domain.model.AdminUser
import com.dogo.klotinecommercemvvm.domain.useCase.store.AdminUseCases
import com.dogo.klotinecommercemvvm.domain.util.Resource
import com.dogo.klotinecommercemvvm.presentation.components.AppAsyncImage
import com.dogo.klotinecommercemvvm.presentation.components.DefaultTopBar
import com.dogo.klotinecommercemvvm.presentation.components.LocalAppMessenger
import com.dogo.klotinecommercemvvm.presentation.components.MessageType
import com.dogo.klotinecommercemvvm.presentation.components.NeuCard
import com.dogo.klotinecommercemvvm.presentation.components.ResourceView
import com.dogo.klotinecommercemvvm.presentation.screens.orders.components.formatOrderDate
import com.dogo.klotinecommercemvvm.ui.theme.AppTheme
import com.dogo.klotinecommercemvvm.ui.theme.Radius
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class UserFilter(val label: String, val role: String?, val active: Boolean?) {
    TODOS("Todos", null, null), ADMINS("Admins", "ADMIN", null), INACTIVOS("Desactivados", null, false)
}

@HiltViewModel
class AdminUsersViewModel @Inject constructor(private val admin: AdminUseCases) : ViewModel() {
    var users by mutableStateOf<Resource<List<AdminUser>>?>(null)
        private set
    var query by mutableStateOf("")
        private set
    var filter by mutableStateOf(UserFilter.TODOS)
        private set
    var selected by mutableStateOf<AdminUser?>(null)
    private var searchJob: Job? = null
    private val _messages = Channel<Pair<String, Boolean>>(Channel.BUFFERED)
    val messages = _messages.receiveAsFlow()

    init { load() }

    fun load() = viewModelScope.launch {
        users = Resource.Loading
        users = admin.users(query.ifBlank { null }, filter.role, filter.active)
    }

    // búsqueda con espera para no pedir en cada letra
    fun onQuery(value: String) {
        query = value
        searchJob?.cancel()
        searchJob = viewModelScope.launch { delay(350); load() }
    }

    fun onFilter(value: UserFilter) { filter = value; load() }

    fun act(action: suspend () -> Resource<AdminUser>, ok: String) = viewModelScope.launch {
        when (val r = action()) {
            is Resource.Success -> { _messages.send(ok to true); selected = null; load() }
            is Resource.Failure -> _messages.send(r.message to false)
            else -> Unit
        }
    }

    fun toggleActive(u: AdminUser) = act({ admin.setActive(u.id, !u.active) }, if (u.active) "Cuenta desactivada" else "Cuenta activada")
    fun toggleAdmin(u: AdminUser) = act({ if (u.isAdmin) admin.revoke(u.id) else admin.promote(u.id) },
        if (u.isAdmin) "Permisos de admin revocados" else "Ahora es administrador")
}

@Composable
fun AdminUsersScreen(navController: NavHostController, vm: AdminUsersViewModel = hiltViewModel()) {
    val messenger = LocalAppMessenger.current
    LaunchedEffect(Unit) { vm.messages.collect { (m, ok) -> messenger.show(m, if (ok) MessageType.Success else MessageType.Error) } }
    Scaffold(
        containerColor = AppTheme.colors.screen,
        topBar = { NeuTopBar(title = "Usuarios", subtitle = "Cuentas y permisos", onBack = { navController.popBackStack() }) }
    ) { padding ->
        Column(Modifier.padding(padding)) {
            NeuSearchField(
                vm.query, vm::onQuery,
                Modifier.fillMaxWidth().padding(horizontal = Spacing.screenH, vertical = Spacing.sm),
                placeholder = "Buscar por nombre, correo o teléfono"
            )
            Row(Modifier.padding(horizontal = Spacing.screenH, vertical = Spacing.xs), horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                UserFilter.entries.forEach { f -> NeuChip(f.label, vm.filter == f, { vm.onFilter(f) }) }
            }
            ResourceView(vm.users, PaddingValues(), "No hay usuarios", { vm.load() }) { list ->
                LazyColumn(contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(list, key = { it.id }) { u -> UserRow(u) { vm.selected = u } }
                }
            }
        }
    }
    vm.selected?.let { u -> UserSheet(u, vm) }
}

@Composable
private fun UserSheet(u: AdminUser, vm: AdminUsersViewModel) {
    // cambiar permisos o desactivar cierra sus sesiones: se confirma antes
    var confirm by remember { mutableStateOf<String?>(null) }
    NeuSheet(onDismiss = { vm.selected = null }, title = u.fullName) {
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            KeyValueRow("Correo", u.email ?: "-")
            KeyValueRow("Teléfono", u.phone ?: "-")
            KeyValueRow("Registrado", formatOrderDate(u.createdAt))
            KeyValueRow("Último ingreso", formatOrderDate(u.lastLoginAt))
            Text("Al cambiar permisos o desactivar, sus sesiones se cierran en todos sus celulares.",
                style = MaterialTheme.typography.bodySmall, color = AppTheme.colors.textSecondary, modifier = Modifier.padding(vertical = Spacing.sm))
            NeuButton(if (u.isAdmin) "Revocar administrador" else "Hacer administrador", { confirm = "admin" },
                Modifier.fillMaxWidth(), variant = ButtonVariant.Secondary, icon = AppIcons.Shield)
            NeuButton(if (u.active) "Desactivar cuenta" else "Activar cuenta", { confirm = "active" },
                Modifier.fillMaxWidth(), variant = if (u.active) ButtonVariant.Danger else ButtonVariant.Primary)
        }
    }
    when (confirm) {
        "admin" -> NeuDialog(
            onDismiss = { confirm = null },
            title = if (u.isAdmin) "Revocar administrador" else "Hacer administrador",
            message = if (u.isAdmin) "${u.fullName} perderá el acceso a la gestión de la tienda." else "${u.fullName} podrá gestionar productos, pedidos y usuarios.",
            icon = AppIcons.Shield,
            tone = if (u.isAdmin) Tone.Danger else Tone.Brand,
            confirmText = "Confirmar",
            destructive = u.isAdmin,
            onConfirm = { confirm = null; vm.toggleAdmin(u) }
        )
        "active" -> NeuDialog(
            onDismiss = { confirm = null },
            title = if (u.active) "Desactivar cuenta" else "Activar cuenta",
            message = if (u.active) "${u.fullName} no podrá iniciar sesión hasta que la actives de nuevo." else "${u.fullName} podrá volver a iniciar sesión.",
            tone = if (u.active) Tone.Danger else Tone.Success,
            confirmText = if (u.active) "Desactivar" else "Activar",
            destructive = u.active,
            onConfirm = { confirm = null; vm.toggleActive(u) }
        )
    }
}

@Composable
private fun UserRow(u: AdminUser, onClick: () -> Unit) {
    val colors = AppTheme.colors
    NeuCard(Modifier.fillMaxWidth(), onClick = onClick, contentPadding = PaddingValues(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AppAsyncImage(variant = ImageVariant.Small, modifier = Modifier.size(44.dp).clip(CircleShape), model = u.image, contentDescription = null)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(u.fullName, fontWeight = FontWeight.Bold, color = colors.textPrimary, maxLines = 1)
                Text(u.email ?: "", fontSize = 12.sp, color = colors.textSecondary, maxLines = 1)
            }
            Column(horizontalAlignment = Alignment.End) {
                if (u.isAdmin) StatusBadge("Admin", Tone.Brand)
                if (!u.active) StatusBadge("Desactivado", Tone.Danger)
            }
        }
    }
}
