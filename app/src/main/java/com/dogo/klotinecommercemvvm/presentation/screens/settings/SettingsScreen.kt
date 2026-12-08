package com.dogo.klotinecommercemvvm.presentation.screens.settings

import com.dogo.klotinecommercemvvm.presentation.components.NeuDivider
import com.dogo.klotinecommercemvvm.presentation.components.NeuSwitch
import androidx.compose.runtime.getValue
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.collectAsState
import com.dogo.klotinecommercemvvm.presentation.components.NeuCard
import com.dogo.klotinecommercemvvm.presentation.components.NeuSegmented
import com.dogo.klotinecommercemvvm.ui.theme.AppTheme
import com.dogo.klotinecommercemvvm.ui.theme.ThemeMode
import android.Manifest
import android.app.Activity
import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.IntentCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavHostController
import com.dogo.klotinecommercemvvm.presentation.components.AppIcons
import com.dogo.klotinecommercemvvm.presentation.components.DefaultTopBar
import com.dogo.klotinecommercemvvm.presentation.navigation.screen.client.ClientScreen
import com.dogo.klotinecommercemvvm.presentation.navigation.screen.client.ShoppingBagScreen

@Composable
fun SettingsScreen(navController: NavHostController, isAdmin: Boolean, vm: SettingsViewModel = hiltViewModel()) {
    val context = LocalContext.current

    // al volver de los ajustes del sistema se revisa el permiso
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(lifecycle) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) vm.refreshPermission()
        }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        vm.refreshPermission()
    }

    // selector de tonos del sistema (incluye "Silencio")
    val ringtoneLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val uri = result.data?.let {
                IntentCompat.getParcelableExtra(it, RingtoneManager.EXTRA_RINGTONE_PICKED_URI, Uri::class.java)
            }
            vm.changeSound(uri)
        }
    }

    val openSystemSettings = {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
        } else {
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}"))
        }
        context.startActivity(intent)
    }

    Scaffold(
        topBar = { DefaultTopBar(title = "Ajustes", upAvailable = true, navController = navController) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SettingsCard(title = "Apariencia") {
                val mode by vm.themeMode.collectAsState()
                Text(
                    "Tema",
                    color = AppTheme.colors.textSecondary,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
                NeuSegmented(
                    options = ThemeMode.entries,
                    selected = mode,
                    label = { it.label },
                    onSelect = vm::changeTheme,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            SettingsCard(title = "Notificaciones") {
                if (!vm.systemAllowed) {
                    SettingsRow(
                        icon = Icons.Default.Warning,
                        iconTint = AppTheme.colors.danger,
                        title = "Notificaciones bloqueadas",
                        subtitle = "Toca para permitirlas en este celular",
                        onClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                            openSystemSettings()
                        }
                    )
                    RowDivider()
                }
                SwitchRow(
                    icon = Icons.Default.Notifications,
                    title = "Recibir notificaciones",
                    subtitle = if (isAdmin) "Pagos recibidos de tus clientes" else "Pago confirmado, en camino y entregado",
                    checked = vm.enabled,
                    onChange = vm::changeEnabled
                )
                RowDivider()
                SettingsRow(
                    icon = Icons.Default.Notifications,
                    title = "Tono",
                    subtitle = vm.soundName,
                    enabled = vm.enabled,
                    onClick = {
                        ringtoneLauncher.launch(Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
                            putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_NOTIFICATION)
                            putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, "Tono de las notificaciones")
                            putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, true)
                            putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
                            putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, vm.soundUri)
                        })
                    }
                )
                RowDivider()
                SwitchRow(
                    icon = Icons.Default.Notifications,
                    title = "Vibrar",
                    subtitle = null,
                    checked = vm.vibrate,
                    enabled = vm.enabled,
                    onChange = vm::changeVibrate
                )
                RowDivider()
                SettingsRow(
                    icon = Icons.Default.Send,
                    title = "Probar notificación",
                    subtitle = "Escucha cómo sonará",
                    enabled = vm.enabled && vm.systemAllowed,
                    onClick = vm::test
                )
            }

            if (!isAdmin) {
                SettingsCard(title = "Mi cuenta") {
                    SettingsRow(
                        icon = Icons.Default.LocationOn,
                        title = "Mis direcciones",
                        subtitle = "Agrega o edita dónde recibes tus pedidos",
                        onClick = { navController.navigate(ShoppingBagScreen.addressList.manage()) }
                    )
                    RowDivider()
                    SettingsRow(
                        icon = AppIcons.Shipping,
                        title = "Mis pedidos",
                        subtitle = "Estado, guía de envío y comprobantes",
                        onClick = { navController.navigate(ClientScreen.orders.route) { launchSingleTop = true } }
                    )
                }
            }

            SettingsCard(title = "Envíos") {
                Text(
                    text = if (isAdmin) {
                        "Cuando te paguen, el pedido aparece en Pedidos como \"Empacando\". Al entregarlo a la " +
                                "transportadora (Interrapidísimo, Servientrega...), márcalo \"En camino\" con el número de guía, " +
                                "y \"Entregado\" cuando llegue. El cliente recibe un aviso en cada paso."
                    } else {
                        "Enviamos con transportadoras como Interrapidísimo o Servientrega. Cuando tu pedido salga te " +
                                "avisamos con el número de guía para que lo rastrees, y otra vez cuando sea entregado."
                    },
                    fontSize = 13.sp,
                    color = AppTheme.colors.textSecondary
                )
            }

            SettingsCard(title = "Acerca de") {
                SettingsRow(
                    icon = Icons.Default.Info,
                    title = "Versión",
                    subtitle = appVersion(context),
                    showArrow = false,
                    onClick = null
                )
            }
        }
    }
}

private fun appVersion(context: android.content.Context): String = try {
    context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "-"
} catch (e: Exception) {
    "-"
}

@Composable
private fun SettingsCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column {
        Text(title, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(start = 4.dp, bottom = 8.dp))
        NeuCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            content = content
        )
    }
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    title: String,
    subtitle: String?,
    enabled: Boolean = true,
    iconTint: Color = AppTheme.colors.primary,
    showArrow: Boolean = true,
    onClick: (() -> Unit)?
) {
    val alpha = if (enabled) 1f else 0.45f
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null && enabled) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = iconTint.copy(alpha = alpha), modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = AppTheme.colors.textPrimary.copy(alpha = alpha))
            if (subtitle != null) Text(subtitle, fontSize = 12.sp, color = AppTheme.colors.textSecondary.copy(alpha = alpha))
        }
        if (showArrow && onClick != null) {
            Icon(Icons.Default.KeyboardArrowRight, contentDescription = null, tint = AppTheme.colors.textTertiary.copy(alpha = alpha))
        }
    }
}

@Composable
private fun SwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String?,
    checked: Boolean,
    enabled: Boolean = true,
    onChange: (Boolean) -> Unit
) {
    val alpha = if (enabled) 1f else 0.45f
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = AppTheme.colors.primary.copy(alpha = alpha), modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = AppTheme.colors.textPrimary.copy(alpha = alpha))
            if (subtitle != null) Text(subtitle, fontSize = 12.sp, color = AppTheme.colors.textSecondary.copy(alpha = alpha))
        }
        NeuSwitch(checked = checked, onCheckedChange = onChange, enabled = enabled, contentDescription = title)
    }
}

@Composable
private fun RowDivider() = NeuDivider()
