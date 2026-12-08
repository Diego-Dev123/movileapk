package com.dogo.klotinecommercemvvm.presentation.screens.client.lists

import com.dogo.klotinecommercemvvm.presentation.components.ButtonSize
import com.dogo.klotinecommercemvvm.presentation.components.ButtonVariant
import com.dogo.klotinecommercemvvm.presentation.components.NeuButton
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavHostController
import com.dogo.klotinecommercemvvm.domain.model.Product
import com.dogo.klotinecommercemvvm.domain.useCase.engagement.EngagementUseCases
import com.dogo.klotinecommercemvvm.domain.util.Resource
import com.dogo.klotinecommercemvvm.notification.UserLists
import com.dogo.klotinecommercemvvm.presentation.components.DefaultTopBar
import com.dogo.klotinecommercemvvm.presentation.components.NeuSegmented
import com.dogo.klotinecommercemvvm.presentation.components.ResourceView
import com.dogo.klotinecommercemvvm.presentation.screens.client.product.list.components.ClientProductListItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class MyList(val label: String) { DESEOS("Deseos"), VISTOS("Vistos"), CALIFICAR("Por calificar") }

@HiltViewModel
class MyListsViewModel @Inject constructor(private val engagement: EngagementUseCases) : ViewModel() {
    var tab by mutableStateOf(MyList.DESEOS)
        private set
    var favorites by mutableStateOf<Resource<List<Product>>?>(null)
        private set
    var pending by mutableStateOf<Resource<List<Product>>?>(null)
        private set
    val recent = engagement.recentViews().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun onTab(value: MyList) { tab = value; refresh() }

    fun refresh() = viewModelScope.launch {
        when (tab) {
            MyList.DESEOS -> {
                if (favorites !is Resource.Success) favorites = Resource.Loading
                favorites = engagement.favorites().also { r ->
                    if (r is Resource.Success) UserLists.setFavorites(r.data.mapNotNull { it.id?.toLongOrNull() })
                }
            }
            MyList.CALIFICAR -> {
                if (pending !is Resource.Success) pending = Resource.Loading
                pending = engagement.pendingReviews()
            }
            MyList.VISTOS -> Unit
        }
    }

    fun clearRecent() = viewModelScope.launch { engagement.clearRecentViews() }
}

// lista de deseos, vistos recientemente y productos por calificar
@Composable
fun MyListsScreen(navController: NavHostController, vm: MyListsViewModel = hiltViewModel()) {
    // al volver del detalle se recarga (por si quitó un favorito o ya calificó)
    LaunchedEffect(Unit) { vm.refresh() }
    val recent by vm.recent.collectAsState()
    Scaffold(topBar = { DefaultTopBar(title = "Mis listas", upAvailable = true, navController = navController) }) { padding ->
        Column(Modifier.padding(padding)) {
            Column(Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                NeuSegmented(MyList.entries, vm.tab, { it.label }, vm::onTab)
            }
            when (vm.tab) {
                MyList.DESEOS -> ProductList(vm.favorites, "Toca el corazón de un producto para guardarlo aquí", navController, vm::refresh)
                MyList.CALIFICAR -> ProductList(vm.pending, "No tienes productos por calificar", navController, vm::refresh)
                MyList.VISTOS -> ProductList(Resource.Success(recent), "Aún no has visto productos", navController, {}) {
                    NeuButton("Borrar historial", vm::clearRecent, Modifier.fillMaxWidth(), variant = ButtonVariant.Ghost, size = ButtonSize.Medium)
                }
            }
        }
    }
}

@Composable
private fun ProductList(
    data: Resource<List<Product>>?,
    empty: String,
    navController: NavHostController,
    retry: () -> Unit,
    footer: (@Composable () -> Unit)? = null
) {
    ResourceView(data, PaddingValues(), empty, retry) { list ->
        LazyColumn(contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(list, key = { it.id ?: it.name }) { ClientProductListItem(navController, it) }
            footer?.let { f -> item { f() } }
        }
    }
}
