package com.dogo.klotinecommercemvvm.presentation.screens.admin.tools

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.navigation.NavHostController
import com.dogo.klotinecommercemvvm.notification.SupportBadges
import com.dogo.klotinecommercemvvm.presentation.components.AppIcons
import com.dogo.klotinecommercemvvm.presentation.components.CountBadge
import com.dogo.klotinecommercemvvm.presentation.components.DefaultTopBar
import com.dogo.klotinecommercemvvm.presentation.components.NeuSurface
import com.dogo.klotinecommercemvvm.presentation.components.SectionHeader
import com.dogo.klotinecommercemvvm.presentation.components.Tone
import com.dogo.klotinecommercemvvm.presentation.components.ToneIcon
import com.dogo.klotinecommercemvvm.presentation.components.bottomBarContentPadding
import com.dogo.klotinecommercemvvm.presentation.navigation.screen.admin.AdminScreen
import com.dogo.klotinecommercemvvm.presentation.navigation.screen.admin.AdminTools
import com.dogo.klotinecommercemvvm.presentation.navigation.screen.postsale.PostSaleScreen
import com.dogo.klotinecommercemvvm.ui.theme.AppTheme
import com.dogo.klotinecommercemvvm.ui.theme.NeuDepth
import com.dogo.klotinecommercemvvm.ui.theme.Radius
import com.dogo.klotinecommercemvvm.ui.theme.Spacing

data class AdminTool(val title: String, val subtitle: String, val icon: ImageVector, val route: String, val tone: Tone = Tone.Brand)

// posventa y entregas: lo que se atiende a diario
val serviceTools = listOf(
    AdminTool("Mensajes", "Chat con clientes", AppIcons.Chat, PostSaleScreen.INBOX, Tone.Info),
    AdminTool("Devoluciones", "Aprobar y reembolsar", AppIcons.ReturnArrow, PostSaleScreen.RETURNS, Tone.Warning),
    AdminTool("Entregar en tienda", "Escanear QR de recogida", AppIcons.QrCode, PostSaleScreen.PICKUP_CONFIRM, Tone.Success),
    AdminTool("Puntos de recogida", "Tiendas y horarios", AppIcons.Store, PostSaleScreen.PICKUP_POINTS, Tone.Accent)
)

val adminTools = listOf(
    AdminTool("Reportes", "Ventas, ganancia, IVA", AppIcons.Chart, AdminTools.REPORTS),
    AdminTool("Usuarios", "Activar, permisos", Icons.Outlined.Person, AdminTools.USERS),
    AdminTool("Auditoría", "Cambios de administradores", Icons.Outlined.Info, AdminTools.AUDIT),
    AdminTool("Reseñas", "Moderar y responder", Icons.Outlined.Star, AdminTools.REVIEWS),
    AdminTool("Inventario", "Stock, reservas y alertas", AppIcons.Inventory, AdminTools.INVENTORY),
    AdminTool("Cupones", "Descuentos y límites", AppIcons.Ticket, AdminTools.COUPONS),
    AdminTool("IVA y tienda", "Tarifa general y reservas", Icons.Outlined.Settings, AdminTools.STORE),
    AdminTool("Privacidad", "Sesiones y datos", AppIcons.Shield, PostSaleScreen.PRIVACY),
    AdminTool("Papelera", "Restaurar eliminados", Icons.Outlined.Delete, AdminScreen.trash.route, Tone.Neutral)
)

@Composable
fun AdminToolsScreen(navController: NavHostController) {
    val unread by SupportBadges.unread.collectAsState()
    val returns by com.dogo.klotinecommercemvvm.notification.ReturnBadges.pending.collectAsState()
    Scaffold(containerColor = AppTheme.colors.screen, topBar = { DefaultTopBar(title = "Gestión") }) { padding ->
        LazyVerticalGrid(
            columns = GridCells.Adaptive(androidx.compose.ui.unit.Dp(150f)),
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(
                start = Spacing.screenH, end = Spacing.screenH, top = Spacing.sm,
                bottom = bottomBarContentPadding().calculateBottomPadding()
            ),
            horizontalArrangement = Arrangement.spacedBy(Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(Spacing.lg)
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) { SectionHeader("Atención al cliente") }
            items(serviceTools, key = { it.route }) { tool ->
                ToolCard(tool, when (tool.route) { PostSaleScreen.INBOX -> unread; PostSaleScreen.RETURNS -> returns; else -> 0 }) { navController.navigate(tool.route) { launchSingleTop = true } }
            }
            item(span = { GridItemSpan(maxLineSpan) }) { SectionHeader("Tienda", Modifier.padding(top = Spacing.sm)) }
            items(adminTools, key = { it.route }) { tool ->
                ToolCard(tool, 0) { navController.navigate(tool.route) { launchSingleTop = true } }
            }
        }
    }
}

@Composable
private fun ToolCard(tool: AdminTool, badge: Int, onClick: () -> Unit) {
    val c = AppTheme.colors
    NeuSurface(Modifier.fillMaxWidth(), shape = Radius.lg, depth = NeuDepth.Medium, onClick = onClick) {
        Box {
            Column(Modifier.padding(Spacing.lg), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                ToneIcon(tool.icon, tool.tone)
                Text(tool.title, style = MaterialTheme.typography.titleSmall, color = c.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(tool.subtitle, style = MaterialTheme.typography.bodySmall, color = c.textSecondary, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            if (badge > 0) CountBadge(badge, Modifier.align(Alignment.TopEnd).padding(Spacing.md))
        }
    }
}
