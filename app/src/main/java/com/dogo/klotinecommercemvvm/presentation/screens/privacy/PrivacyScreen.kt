package com.dogo.klotinecommercemvvm.presentation.screens.privacy

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavHostController
import com.dogo.klotinecommercemvvm.core.SessionEvents
import com.dogo.klotinecommercemvvm.domain.model.ActiveSession
import com.dogo.klotinecommercemvvm.domain.model.Consents
import com.dogo.klotinecommercemvvm.domain.useCase.auth.AuthUseCase
import com.dogo.klotinecommercemvvm.domain.useCase.privacy.PrivacyUseCases
import com.dogo.klotinecommercemvvm.domain.util.Resource
import com.dogo.klotinecommercemvvm.presentation.components.AppIcons
import com.dogo.klotinecommercemvvm.presentation.components.ButtonSize
import com.dogo.klotinecommercemvvm.presentation.components.ButtonVariant
import com.dogo.klotinecommercemvvm.presentation.components.DefaultTopBar
import com.dogo.klotinecommercemvvm.presentation.components.ErrorStateView
import com.dogo.klotinecommercemvvm.presentation.components.LocalAppMessenger
import com.dogo.klotinecommercemvvm.presentation.components.MessageType
import com.dogo.klotinecommercemvvm.presentation.components.NeuButton
import com.dogo.klotinecommercemvvm.presentation.components.NeuDialog
import com.dogo.klotinecommercemvvm.presentation.components.NeuDivider
import com.dogo.klotinecommercemvvm.presentation.components.NeuSection
import com.dogo.klotinecommercemvvm.presentation.components.NeuSwitch
import com.dogo.klotinecommercemvvm.presentation.components.NeuTextAction
import com.dogo.klotinecommercemvvm.presentation.components.NeuTextField
import com.dogo.klotinecommercemvvm.presentation.components.SkeletonDetail
import com.dogo.klotinecommercemvvm.presentation.components.StatusBadge
import com.dogo.klotinecommercemvvm.presentation.components.Tone
import com.dogo.klotinecommercemvvm.presentation.components.ToneIcon
import com.dogo.klotinecommercemvvm.presentation.screens.orders.components.formatOrderDate
import com.dogo.klotinecommercemvvm.presentation.util.Downloads
import com.dogo.klotinecommercemvvm.ui.theme.AppTheme
import com.dogo.klotinecommercemvvm.ui.theme.Spacing
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class PrivacyViewModel @Inject constructor(
    private val privacy: PrivacyUseCases,
    private val authUseCase: AuthUseCase,
    @ApplicationContext private val context: Context
) : ViewModel() {
    var consents by mutableStateOf<Resource<Consents>?>(null)
        private set
    var sessions by mutableStateOf<List<ActiveSession>>(emptyList())
        private set
    var savingConsent by mutableStateOf(false)
        private set
    var exporting by mutableStateOf(false)
        private set
    var deleting by mutableStateOf(false)
        private set
    var closing by mutableStateOf<String?>(null)
        private set
    var showDelete by mutableStateOf(false)
    var deleteError by mutableStateOf<String?>(null)
        private set

    private val _messages = Channel<Pair<String, Boolean>>(Channel.BUFFERED)
    val messages = _messages.receiveAsFlow()

    init { load() }

    fun load() = viewModelScope.launch {
        consents = Resource.Loading
        consents = privacy.consents()
        loadSessions()
    }

    private suspend fun loadSessions() {
        (privacy.sessions() as? Resource.Success)?.let { sessions = it.data.sortedByDescending { s -> s.current } }
    }

    // optimista y reversible: cada cambio queda en el historial del servidor (Ley 1581)
    fun update(change: (Consents) -> Consents) = viewModelScope.launch {
        val current = (consents as? Resource.Success)?.data ?: return@launch
        if (savingConsent) return@launch
        val next = change(current)
        consents = Resource.Success(next)
        savingConsent = true
        when (val r = privacy.updateConsents(next)) {
            is Resource.Success -> consents = r
            is Resource.Failure -> {
                consents = Resource.Success(current)
                _messages.send(r.message to true)
            }
            Resource.Loading -> Unit
        }
        savingConsent = false
    }

    fun closeSession(id: String) = viewModelScope.launch {
        if (closing != null) return@launch
        closing = id
        when (val r = privacy.closeSession(id)) {
            is Resource.Success -> {
                sessions = sessions.filterNot { it.id == id }
                _messages.send("Sesión cerrada" to false)
            }
            is Resource.Failure -> _messages.send(r.message to true)
            Resource.Loading -> Unit
        }
        closing = null
    }

    fun closeOthers() = viewModelScope.launch {
        if (closing != null) return@launch
        closing = "*"
        when (val r = privacy.closeOthers()) {
            is Resource.Success -> {
                sessions = sessions.filter { it.current }
                _messages.send("Cerraste la sesión en los demás dispositivos" to false)
            }
            is Resource.Failure -> _messages.send(r.message to true)
            Resource.Loading -> Unit
        }
        closing = null
    }

    fun export() = viewModelScope.launch {
        if (exporting) return@launch
        exporting = true
        when (val r = privacy.export()) {
            is Resource.Success -> {
                val name = "dievapp-mis-datos-" + SimpleDateFormat("yyyyMMdd-HHmm", Locale.US).format(Date()) + ".json"
                val saved = runCatching { withContext(Dispatchers.IO) { Downloads.save(context, name, "application/json", r.data) } }
                _messages.send(saved.fold({ "Tus datos se guardaron en $it" to false }, { "No se pudo guardar el archivo" to true }))
            }
            is Resource.Failure -> _messages.send(r.message to true)
            Resource.Loading -> Unit
        }
        exporting = false
    }

    // pide la contraseña otra vez: una sesión robada no basta para borrar la cuenta
    fun deleteAccount(password: String) = viewModelScope.launch {
        if (deleting) return@launch
        deleting = true
        deleteError = null
        when (val r = privacy.deleteAccount(password)) {
            is Resource.Success -> {
                // el servidor ya borró el token de notificaciones junto con la cuenta
                authUseCase.logout()
                SessionEvents.expire("Tu cuenta fue eliminada")
            }
            is Resource.Failure -> deleteError = r.message
            Resource.Loading -> Unit
        }
        deleting = false
    }
}

@Composable
fun PrivacyScreen(navController: NavHostController, vm: PrivacyViewModel = hiltViewModel()) {
    val messenger = LocalAppMessenger.current
    LaunchedEffect(Unit) { vm.messages.collect { (t, e) -> messenger.show(t, if (e) MessageType.Error else MessageType.Success) } }
    val c = AppTheme.colors
    Scaffold(
        containerColor = c.screen,
        topBar = { DefaultTopBar("Privacidad y datos", upAvailable = true, navController = navController) }
    ) { padding ->
        when (val r = vm.consents) {
            null, Resource.Loading -> SkeletonDetail(paddingValues = padding)
            is Resource.Failure -> ErrorStateView(r.message, onRetry = { vm.load() }, paddingValues = padding)
            is Resource.Success -> Column(
                Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState())
                    .padding(horizontal = Spacing.screenH, vertical = Spacing.md),
                verticalArrangement = Arrangement.spacedBy(Spacing.lg)
            ) {
                val consents = r.data
                NeuSection("Tus preferencias", icon = AppIcons.Shield) {
                    Text("Puedes cambiarlas cuando quieras. Los datos necesarios para tus pedidos, pagos y facturación se tratan siempre.",
                        style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                    ConsentRow("Ofertas y novedades", "Correos y mensajes con promociones", consents.marketing, vm.savingConsent) {
                        vm.update { s -> s.copy(marketing = it) }
                    }
                    NeuDivider()
                    ConsentRow("Notificaciones de promociones", "Avisos push de descuentos y lanzamientos", consents.pushPromos, vm.savingConsent) {
                        vm.update { s -> s.copy(pushPromos = it) }
                    }
                    NeuDivider()
                    ConsentRow("Recomendaciones personalizadas", "Usar lo que ves y compras para sugerirte productos", consents.personalization, vm.savingConsent) {
                        vm.update { s -> s.copy(personalization = it) }
                    }
                    NeuDivider()
                    ConsentRow("Estadísticas de uso", "Datos anónimos para mejorar la app", consents.analytics, vm.savingConsent) {
                        vm.update { s -> s.copy(analytics = it) }
                    }
                    consents.privacyAcceptedAt?.let {
                        Text("Aceptaste la política de tratamiento de datos el ${formatOrderDate(it)}", style = MaterialTheme.typography.labelSmall, color = c.textTertiary)
                    }
                }

                NeuSection("Sesiones activas", icon = AppIcons.Device) {
                    vm.sessions.forEachIndexed { i, s ->
                        if (i > 0) NeuDivider()
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                            ToneIcon(AppIcons.Device, if (s.current) Tone.Success else Tone.Neutral, size = androidx.compose.ui.unit.Dp(36f))
                            Column(Modifier.weight(1f)) {
                                Text(s.device ?: "Dispositivo", style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
                                Text(listOfNotNull(s.ip, "activa ${formatOrderDate(s.lastSeenAt ?: s.createdAt)}").joinToString(" · "),
                                    style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                            }
                            if (s.current) StatusBadge("Este equipo", Tone.Success)
                            else NeuTextAction(if (vm.closing == s.id) "Cerrando…" else "Cerrar", { vm.closeSession(s.id) }, color = c.danger)
                        }
                    }
                    if (vm.sessions.count { !it.current } > 0) {
                        NeuButton("Cerrar en los demás dispositivos", vm::closeOthers, Modifier.fillMaxWidth(),
                            variant = ButtonVariant.Secondary, size = ButtonSize.Medium, icon = AppIcons.Logout, loading = vm.closing == "*")
                    }
                }

                NeuSection("Tus datos", icon = AppIcons.Download) {
                    Text("Descarga una copia de tu perfil, direcciones, pedidos, reseñas, mensajes y consentimientos en formato JSON.",
                        style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                    NeuButton("Exportar mis datos", vm::export, Modifier.fillMaxWidth(), variant = ButtonVariant.Secondary,
                        size = ButtonSize.Medium, icon = AppIcons.Download, loading = vm.exporting)
                }

                NeuSection("Eliminar cuenta", icon = AppIcons.Shield) {
                    Text("Se borran tu perfil, direcciones, listas y mensajes, y se cierran todas tus sesiones. " +
                            "Los pedidos y pagos se conservan sin tus datos personales porque la ley exige guardarlos.",
                        style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                    NeuButton("Eliminar mi cuenta", { vm.showDelete = true }, Modifier.fillMaxWidth(), variant = ButtonVariant.Danger, size = ButtonSize.Medium)
                }
                Spacer(Modifier.height(Spacing.sm))
            }
        }
    }
    if (vm.showDelete) DeleteDialog(vm)
}

@Composable
private fun ConsentRow(title: String, subtitle: String, checked: Boolean, saving: Boolean, onChange: (Boolean) -> Unit) {
    val c = AppTheme.colors
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
        }
        NeuSwitch(checked, onChange, enabled = !saving, contentDescription = title)
    }
}

@Composable
private fun DeleteDialog(vm: PrivacyViewModel) {
    var password by rememberSaveable { mutableStateOf("") }
    var confirm by rememberSaveable { mutableStateOf("") }
    NeuDialog(
        onDismiss = { if (!vm.deleting) vm.showDelete = false },
        title = "¿Eliminar tu cuenta?",
        message = "Esta acción no se puede deshacer. Escribe ELIMINAR y tu contraseña para confirmar.",
        icon = AppIcons.Shield,
        tone = Tone.Danger,
        confirmText = "Eliminar",
        onConfirm = { vm.deleteAccount(password) },
        destructive = true,
        loading = vm.deleting,
        confirmEnabled = confirm.trim() == "ELIMINAR" && password.isNotEmpty()
    ) {
        NeuTextField(confirm, { confirm = it }, label = "Escribe ELIMINAR", capitalization = KeyboardCapitalization.Characters, maxLength = 10)
        NeuTextField(password, { password = it }, label = "Contraseña", password = true, errorText = vm.deleteError, maxLength = 100)
    }
}
