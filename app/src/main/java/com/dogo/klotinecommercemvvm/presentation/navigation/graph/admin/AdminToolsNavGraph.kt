package com.dogo.klotinecommercemvvm.presentation.navigation.graph.admin

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.dogo.klotinecommercemvvm.presentation.navigation.screen.admin.AdminScreen
import com.dogo.klotinecommercemvvm.presentation.navigation.screen.admin.AdminTools
import com.dogo.klotinecommercemvvm.presentation.screens.admin.coupons.CouponsScreen
import com.dogo.klotinecommercemvvm.presentation.screens.admin.inventory.InventoryScreen
import com.dogo.klotinecommercemvvm.presentation.screens.admin.store.StoreSettingsScreen
import com.dogo.klotinecommercemvvm.presentation.screens.admin.tools.AdminToolsScreen

fun NavGraphBuilder.AdminToolsNavGraph(navController: NavHostController) {
    composable(AdminScreen.tools.route) { AdminToolsScreen(navController) }
    composable(AdminTools.INVENTORY) { InventoryScreen(navController) }
    composable(AdminTools.COUPONS) { CouponsScreen(navController) }
    composable(AdminTools.STORE) { StoreSettingsScreen(navController) }
    composable(AdminTools.USERS) { com.dogo.klotinecommercemvvm.presentation.screens.admin.users.AdminUsersScreen(navController) }
    composable(AdminTools.AUDIT) { com.dogo.klotinecommercemvvm.presentation.screens.admin.audit.AuditScreen(navController) }
    composable(AdminTools.REVIEWS) { com.dogo.klotinecommercemvvm.presentation.screens.admin.reviews.AdminReviewsScreen(navController) }
    composable(AdminTools.REPORTS) { com.dogo.klotinecommercemvvm.presentation.screens.admin.reports.ReportsScreen(navController) }
}
