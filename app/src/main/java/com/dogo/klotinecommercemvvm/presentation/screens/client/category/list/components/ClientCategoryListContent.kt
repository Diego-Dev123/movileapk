package com.dogo.klotinecommercemvvm.presentation.screens.client.category.list.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.dogo.klotinecommercemvvm.domain.model.Category
import com.dogo.klotinecommercemvvm.presentation.components.bottomBarContentPadding


@Composable
fun ClientCategoryListContent(
    paddingValues: PaddingValues,
    navControlller: NavHostController,
    categories: List<Category>)
{
    //el padding fijo de 55 dp era menor que la barra inferior y dejaba la última categoría tapada
    LazyColumn(
        modifier = Modifier.padding(paddingValues= paddingValues),
        contentPadding = bottomBarContentPadding()
    ) {
        //clave estable por id: Compose reutiliza los items existentes en vez de recomponer toda la lista
        items(
            items = categories,
            key = { it.id.orEmpty() }
        ){
            ClientCategoryListItem(
                navController = navControlller,
                category = it
            )
        }
    }
}