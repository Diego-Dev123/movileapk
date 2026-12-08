package com.dogo.klotinecommercemvvm.notification

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

// ids de favoritos y alertas del usuario: se cargan al entrar y los comparten todas las pantallas
object UserLists {
    private val _favorites = MutableStateFlow<Set<Long>>(emptySet())
    val favorites = _favorites.asStateFlow()
    private val _alerts = MutableStateFlow<Set<Long>>(emptySet())
    val alerts = _alerts.asStateFlow()

    fun setFavorites(ids: Collection<Long>) { _favorites.value = ids.toSet() }
    fun setFavorite(id: Long, on: Boolean) { _favorites.value = if (on) _favorites.value + id else _favorites.value - id }
    fun setAlerts(ids: Collection<Long>) { _alerts.value = ids.toSet() }
    fun setAlert(id: Long, on: Boolean) { _alerts.value = if (on) _alerts.value + id else _alerts.value - id }

    fun clear() {
        _favorites.value = emptySet()
        _alerts.value = emptySet()
    }
}
