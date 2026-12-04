package com.dogo.klotinecommercemvvm.presentation.screens.client.home.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.material3.NavigationBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.dogo.klotinecommercemvvm.presentation.navigation.screen.client.ClientScreen

@Composable
fun ClientButtonBar(navController: NavHostController){
    val screens = listOf(
        ClientScreen.productList,
        ClientScreen.categoryList,
        ClientScreen.profile
    )

    val navBackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackEntry?.destination
    val ButtonBarDestination = screens.any{ it.route == currentDestination?.route}


    //la barra se desliza al entrar/salir de las pantallas internas (p. ej. productos de una categoría)
    AnimatedVisibility(
        visible = ButtonBarDestination,
        enter = slideInVertically(tween(260)) { it } + fadeIn(tween(260)),
        exit = slideOutVertically(tween(200)) { it } + fadeOut(tween(200))
    ){
        NavigationBar{
            screens.forEach {screen ->
                ClientButtonBarItem(
                    screen = screen,
                    currentDestination = currentDestination,
                    navController = navController
                )
            }
        }
    }

}