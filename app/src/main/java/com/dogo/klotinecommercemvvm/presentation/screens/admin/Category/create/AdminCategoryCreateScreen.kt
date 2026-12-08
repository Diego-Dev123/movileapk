package com.dogo.klotinecommercemvvm.presentation.screens.admin.Category.create

import com.dogo.klotinecommercemvvm.ui.theme.AppTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import com.dogo.klotinecommercemvvm.presentation.components.DefaultTopBar
import com.dogo.klotinecommercemvvm.presentation.screens.admin.Category.create.components.AdminCategoryCreateContent
import com.dogo.klotinecommercemvvm.presentation.screens.admin.Category.create.components.CreateCategory


@Composable
fun AdminCategoryCreateScreen(navController: NavHostController){

    Scaffold(
        topBar = {
            DefaultTopBar(
                title = "Nueva categoría",
                upAvailable = true,
                navController = navController
            )
        },
        containerColor = AppTheme.colors.screen
    ) { paddingValues ->
        AdminCategoryCreateContent(paddingValues = paddingValues)
    }
    CreateCategory()
}