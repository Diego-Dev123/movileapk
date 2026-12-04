package com.dogo.klotinecommercemvvm.presentation.screens.admin.Category.list.components


import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import com.dogo.klotinecommercemvvm.domain.model.Category



@Composable
fun AdminCategoryListContent(
    navController: NavHostController,
    paddingValues: PaddingValues,
    categories: List<Category>,
    onDelete: (Category) -> Unit
){


    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(paddingValues = paddingValues),
        //espacio para que la barra de navegación y el botón + no tapen la última categoría
        contentPadding = PaddingValues(bottom = 160.dp)
    ) {
        //clave estable por id: Compose reutiliza los items existentes en vez de recomponer toda la lista
        items(
            items = categories,
            key = { it.id.orEmpty() }
        ){
            category ->
            AdminCategoryListItem(navController, category, onDelete)
        }
    }
}