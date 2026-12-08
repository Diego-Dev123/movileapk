package com.dogo.klotinecommercemvvm.notification

import android.content.Context
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

// último estado avisado de cada pedido ("admin:12" -> "EMPACANDO"): evita avisar dos veces lo mismo
class OrderStatusStore(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun get(audience: String, orderId: Long): String? = prefs.getString("$audience:$orderId", null)

    fun put(audience: String, orderId: Long, status: String) = prefs.edit { putString("$audience:$orderId", status) }

    // la primera consulta solo guarda lo que hay, sin avisar pedidos viejos
    fun hasBaseline(audience: String) = prefs.getBoolean("baseline:$audience", false)

    fun markBaseline(audience: String) = prefs.edit { putBoolean("baseline:$audience", true) }

    // al cerrar sesión: otra cuenta empieza de cero
    fun clear() = prefs.edit { clear() }

    private companion object {
        const val PREFS = "order_status_store"
    }
}

// número que se ve sobre la pestaña "Pedidos"
object OrderBadges {
    private val _count = MutableStateFlow(0)
    val count = _count.asStateFlow()

    fun set(value: Int) {
        _count.value = value
    }
}
