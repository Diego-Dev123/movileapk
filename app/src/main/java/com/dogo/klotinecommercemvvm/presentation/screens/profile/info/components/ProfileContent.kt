package com.dogo.klotinecommercemvvm.presentation.screens.profile.info.components

import android.app.Activity
import android.content.Intent
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.dogo.klotinecommercemvvm.R
import com.dogo.klotinecommercemvvm.notification.SupportBadges
import com.dogo.klotinecommercemvvm.presentation.MainActivity
import com.dogo.klotinecommercemvvm.presentation.components.AppAsyncImage
import com.dogo.klotinecommercemvvm.presentation.components.AppIcons
import com.dogo.klotinecommercemvvm.presentation.components.ButtonVariant
import com.dogo.klotinecommercemvvm.presentation.components.CountBadge
import com.dogo.klotinecommercemvvm.presentation.components.KeyValueRow
import com.dogo.klotinecommercemvvm.presentation.components.NeuButton
import com.dogo.klotinecommercemvvm.presentation.components.NeuIconButton
import com.dogo.klotinecommercemvvm.presentation.components.NeuListRow
import com.dogo.klotinecommercemvvm.presentation.components.NeuSection
import com.dogo.klotinecommercemvvm.presentation.components.NeuSurface
import com.dogo.klotinecommercemvvm.presentation.components.Tone
import com.dogo.klotinecommercemvvm.presentation.components.bottomBarContentPadding
import com.dogo.klotinecommercemvvm.presentation.navigation.Graph
import com.dogo.klotinecommercemvvm.presentation.navigation.screen.orders.OrdersScreen
import com.dogo.klotinecommercemvvm.presentation.navigation.screen.postsale.PostSaleScreen
import com.dogo.klotinecommercemvvm.presentation.screens.profile.info.ProfileViewModel
import com.dogo.klotinecommercemvvm.ui.theme.AppTheme
import com.dogo.klotinecommercemvvm.ui.theme.NeuDepth
import com.dogo.klotinecommercemvvm.ui.theme.Spacing
import com.dogo.klotinecommercemvvm.ui.theme.neumorphic

@Composable
fun ProfileContent(paddingValues: PaddingValues, navController: NavHostController, vm: ProfileViewModel = hiltViewModel()) {
    val activity = LocalActivity.current as? Activity
    val c = AppTheme.colors
    val unread by SupportBadges.unread.collectAsState()
    // la navegación del cliente registra las rutas de compra; la del admin no
    val isClient = navController.graph.findNode(OrdersScreen.myLists.route) != null

    val openEdit: () -> Unit = {
        vm.user?.let { user ->
            navController.navigate(route = "${Graph.PROFILE}/${user.toJson()}") { launchSingleTop = true }
        }
    }
    val go: (String) -> Unit = { route -> navController.navigate(route) { launchSingleTop = true } }

    Column(
        Modifier
            .padding(paddingValues)
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Spacing.screenH)
            .padding(top = Spacing.md, bottom = bottomBarContentPadding().calculateBottomPadding()),
        verticalArrangement = Arrangement.spacedBy(Spacing.lg)
    ) {
        // acciones rápidas
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Spacing.md, Alignment.End)) {
            if ((vm.user?.roles?.size ?: 0) > 1) {
                NeuIconButton(AppIcons.Group, "Cambiar de rol", {
                    activity?.finish()
                    activity?.startActivity(Intent(activity, MainActivity::class.java).putExtra(MainActivity.EXTRA_ROLE_SWITCH, true))
                })
            }
            if (isClient) NeuIconButton(Icons.Default.Favorite, "Mis listas", { go(OrdersScreen.myLists.route) })
            NeuIconButton(Icons.Default.Settings, "Ajustes", { go(OrdersScreen.settings.route) })
        }

        // tarjeta de identidad: foto en un pozo hundido y lápiz en relieve
        NeuSurface(Modifier.fillMaxWidth(), depth = NeuDepth.Medium) {
            Column(Modifier.padding(Spacing.xl), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                Box(Modifier.size(132.dp)) {
                    Box(Modifier.fillMaxSize().neumorphic(c, CircleShape, NeuDepth.Inset(5.dp)).padding(8.dp)) {
                        val avatar = Modifier.fillMaxSize().clip(CircleShape)
                        if (!vm.user?.image.isNullOrBlank()) {
                            AppAsyncImage(vm.user?.image, "Foto de perfil", avatar, contentScale = ContentScale.Crop)
                        } else {
                            Image(painterResource(R.drawable.user_image), "Foto de perfil", avatar)
                        }
                    }
                    NeuIconButton(
                        Icons.Outlined.Edit, "Editar perfil", openEdit,
                        Modifier.align(Alignment.BottomEnd).offset(x = 4.dp, y = 4.dp),
                        size = 40.dp, tint = c.onPrimary, container = c.primary
                    )
                }
                Text(
                    listOfNotNull(vm.user?.name, vm.user?.lastname).joinToString(" "),
                    style = MaterialTheme.typography.titleLarge, color = c.textPrimary, textAlign = TextAlign.Center
                )
                Text(vm.user?.email.orEmpty(), style = MaterialTheme.typography.bodyMedium, color = c.textSecondary)
            }
        }

        NeuSection("Mis datos", icon = Icons.Default.Person) {
            KeyValueRow("Nombre", listOfNotNull(vm.user?.name, vm.user?.lastname).joinToString(" "))
            KeyValueRow("Correo", vm.user?.email.orEmpty())
            KeyValueRow("Teléfono", vm.user?.phone ?: "-")
            NeuButton("Actualizar información", openEdit, Modifier.fillMaxWidth().padding(top = Spacing.xs), variant = ButtonVariant.Secondary,
                icon = Icons.Outlined.Edit)
        }

        if (isClient) {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
                NeuListRow("Ayuda y soporte", subtitle = "Chatea con nosotros", icon = AppIcons.Chat, tone = Tone.Info,
                    onClick = { go(PostSaleScreen.support()) },
                    trailing = if (unread > 0) ({ CountBadge(unread) }) else null)
                NeuListRow("Mis devoluciones", subtitle = "Solicitudes y reembolsos", icon = AppIcons.ReturnArrow, tone = Tone.Warning,
                    onClick = { go(PostSaleScreen.RETURNS) })
                NeuListRow("Lanzamientos y preventas", subtitle = "Lo que viene y recordatorios", icon = AppIcons.Launch, tone = Tone.Accent,
                    onClick = { go(PostSaleScreen.LAUNCHES) })
            }
        }
        NeuListRow("Privacidad y datos", subtitle = "Consentimientos, sesiones y tu cuenta", icon = AppIcons.Shield, tone = Tone.Neutral,
            onClick = { go(PostSaleScreen.PRIVACY) })

        NeuButton(
            "Cerrar sesión",
            {
                vm.logout {
                    activity?.finish()
                    activity?.startActivity(Intent(activity, MainActivity::class.java))
                }
            },
            Modifier.fillMaxWidth(),
            variant = ButtonVariant.Ghost,
            icon = AppIcons.Logout,
            loading = vm.loggingOut
        )
        Spacer(Modifier.height(Spacing.sm))
    }
}

