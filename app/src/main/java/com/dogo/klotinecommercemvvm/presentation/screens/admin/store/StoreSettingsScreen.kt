package com.dogo.klotinecommercemvvm.presentation.screens.admin.store

import com.dogo.klotinecommercemvvm.ui.theme.Spacing
import com.dogo.klotinecommercemvvm.presentation.components.NeuButton
import com.dogo.klotinecommercemvvm.presentation.components.NeuTextField
import com.dogo.klotinecommercemvvm.presentation.components.NeuTopBar
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavHostController
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import com.dogo.klotinecommercemvvm.domain.model.StoreSettings
import com.dogo.klotinecommercemvvm.domain.useCase.store.StoreUseCases
import com.dogo.klotinecommercemvvm.domain.util.Resource
import com.dogo.klotinecommercemvvm.presentation.components.DefaultButton
import com.dogo.klotinecommercemvvm.presentation.components.DefaultTopBar
import com.dogo.klotinecommercemvvm.presentation.components.LocalAppMessenger
import com.dogo.klotinecommercemvvm.presentation.components.MessageType
import com.dogo.klotinecommercemvvm.presentation.components.NeuCard
import com.dogo.klotinecommercemvvm.ui.theme.AppTheme
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class StoreSettingsViewModel @Inject constructor(private val store: StoreUseCases) : ViewModel() {
    var taxRate by mutableStateOf("")
    var minutes by mutableStateOf("")
    var loading by mutableStateOf(true)
        private set
    private val _messages = Channel<Pair<String, Boolean>>(Channel.BUFFERED)
    val messages = _messages.receiveAsFlow()

    init {
        viewModelScope.launch {
            when (val r = store.settings()) {
                is Resource.Success -> {
                    taxRate = r.data.generalTaxRate?.let { if (it % 1.0 == 0.0) it.toInt().toString() else it.toString() } ?: ""
                    minutes = r.data.reservationMinutes?.toString() ?: ""
                }
                is Resource.Failure -> _messages.send(r.message to false)
                else -> Unit
            }
            loading = false
        }
    }

    fun save() = viewModelScope.launch {
        loading = true
        val r = store.updateSettings(StoreSettings(taxRate.toDoubleOrNull(), minutes.toIntOrNull()))
        _messages.send(if (r is Resource.Failure) r.message to false else "Configuración guardada" to true)
        loading = false
    }
}

// IVA general (los productos pueden tener su propia tarifa) y minutos de reserva de stock
@Composable
fun StoreSettingsScreen(navController: NavHostController, vm: StoreSettingsViewModel = hiltViewModel()) {
    val messenger = LocalAppMessenger.current
    LaunchedEffect(Unit) {
        vm.messages.collect { (m, ok) -> messenger.show(m, if (ok) MessageType.Success else MessageType.Error) }
    }
    Scaffold(
        containerColor = AppTheme.colors.screen,
        topBar = { NeuTopBar(title = "IVA y tienda", onBack = { navController.popBackStack() }) }
    ) { padding ->
        Column(Modifier.padding(padding).padding(horizontal = Spacing.screenH, vertical = Spacing.md), verticalArrangement = Arrangement.spacedBy(Spacing.lg)) {
            NeuCard(Modifier.fillMaxWidth()) {
                Text("IVA general", fontWeight = FontWeight.Bold, color = AppTheme.colors.textPrimary)
                Text(
                    "Los precios ya incluyen IVA. La tarifa se guarda en cada pedido: cambiarla no altera pedidos anteriores. " +
                        "Puedes poner 0 %, 5 % o 19 % por producto al editarlo.",
                    fontSize = 12.sp, color = AppTheme.colors.textSecondary
                )
                NeuTextField(
                    vm.taxRate, { vm.taxRate = it.filter { c -> c.isDigit() || c == '.' }.take(5) },
                    Modifier.fillMaxWidth().padding(top = Spacing.sm),
                    label = "Tarifa general (%)", keyboardType = KeyboardType.Decimal
                )
            }
            NeuCard(Modifier.fillMaxWidth()) {
                Text("Reserva de stock al pagar", fontWeight = FontWeight.Bold, color = AppTheme.colors.textPrimary)
                Text("Minutos que se apartan las unidades mientras el cliente paga en Mercado Pago.",
                    fontSize = 12.sp, color = AppTheme.colors.textSecondary)
                NeuTextField(
                    vm.minutes, { vm.minutes = it.filter(Char::isDigit).take(4) },
                    Modifier.fillMaxWidth().padding(top = Spacing.sm),
                    label = "Minutos (5 a 1440)", keyboardType = KeyboardType.Number
                )
            }
            NeuButton("Guardar", { vm.save() }, Modifier.fillMaxWidth(), icon = Icons.Default.Check, loading = vm.loading)
        }
    }
}
