package com.dogo.klotinecommercemvvm.presentation.navigation.graph.postsale

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.dogo.klotinecommercemvvm.presentation.navigation.screen.postsale.PostSaleScreen
import com.dogo.klotinecommercemvvm.presentation.screens.postsale.launches.LaunchesScreen
import com.dogo.klotinecommercemvvm.presentation.screens.postsale.pickup.PickupConfirmScreen
import com.dogo.klotinecommercemvvm.presentation.screens.postsale.pickup.PickupPointsScreen
import com.dogo.klotinecommercemvvm.presentation.screens.postsale.returns.ReturnCreateScreen
import com.dogo.klotinecommercemvvm.presentation.screens.postsale.returns.ReturnDetailScreen
import com.dogo.klotinecommercemvvm.presentation.screens.postsale.returns.ReturnsListScreen
import com.dogo.klotinecommercemvvm.presentation.screens.postsale.support.SupportChatScreen
import com.dogo.klotinecommercemvvm.presentation.screens.postsale.support.SupportInboxScreen
import com.dogo.klotinecommercemvvm.presentation.screens.privacy.PrivacyScreen

// soporte, devoluciones, recogida, lanzamientos y privacidad (cada rol registra solo lo suyo)
fun NavGraphBuilder.PostSaleNavGraph(navController: NavHostController, isAdmin: Boolean) {
    composable(
        route = PostSaleScreen.SUPPORT,
        arguments = listOf(
            navArgument(PostSaleScreen.ARG_CONVERSATION) { type = NavType.LongType; defaultValue = 0L },
            navArgument(PostSaleScreen.ARG_ORDER) { type = NavType.LongType; defaultValue = 0L },
            navArgument(PostSaleScreen.ARG_NAME) { type = NavType.StringType; defaultValue = "" }
        )
    ) { SupportChatScreen(navController) }

    composable(PostSaleScreen.RETURNS) { ReturnsListScreen(navController, admin = isAdmin) }
    composable(PostSaleScreen.RETURN_DETAIL) { ReturnDetailScreen(navController, admin = isAdmin) }
    composable(PostSaleScreen.PRIVACY) { PrivacyScreen(navController) }

    if (isAdmin) {
        composable(PostSaleScreen.INBOX) { SupportInboxScreen(navController) }
        composable(PostSaleScreen.PICKUP_CONFIRM) { PickupConfirmScreen(navController) }
        composable(PostSaleScreen.PICKUP_POINTS) { PickupPointsScreen(navController) }
        composable(
            route = PostSaleScreen.PICKUP_LOCATION,
            arguments = listOf(navArgument(com.dogo.klotinecommercemvvm.presentation.screens.client.address.form.ClientAddressFormViewModel.ADDRESS_ARG) {
                type = NavType.StringType; nullable = true; defaultValue = null
            })
        ) { com.dogo.klotinecommercemvvm.presentation.screens.client.address.form.ClientAddressFormScreen(navController, pickOnly = true) }
    } else {
        composable(PostSaleScreen.RETURN_NEW) { ReturnCreateScreen(navController) }
        composable(PostSaleScreen.LAUNCHES) { LaunchesScreen(navController) }
    }
}
