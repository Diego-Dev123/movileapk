package com.dogo.klotinecommercemvvm.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.dogo.klotinecommercemvvm.ui.theme.Motion

/** Pestaña de la barra inferior: ruta + presentación. */
data class BottomTab(val route: String, val label: String, val icon: ImageVector, val badge: Int = 0)

/**
 * Barra inferior compartida por cliente y admin. Solo aparece en las pestañas raíz y
 * se desliza al entrar a pantallas internas (la animación se puede interrumpir).
 */
@Composable
fun RoleBottomBar(navController: NavHostController, tabs: List<BottomTab>) {
    val entry by navController.currentBackStackEntryAsState()
    val destination = entry?.destination
    val visible = tabs.any { it.route == destination?.route }
    val selected = tabs.indexOfFirst { tab -> destination?.hierarchy?.any { it.route == tab.route } == true }

    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(Motion.enter()) { it } + fadeIn(Motion.enter()),
        exit = slideOutVertically(Motion.exit()) { it } + fadeOut(Motion.exit())
    ) {
        NeuBottomBar(
            items = tabs.map { NeuNavItem(it.label, it.icon, it.badge) },
            selectedIndex = selected.coerceAtLeast(0),
            onSelect = { i ->
                navController.navigate(tabs[i].route) {
                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            }
        )
    }
}
