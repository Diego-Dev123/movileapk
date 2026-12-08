package com.dogo.klotinecommercemvvm.presentation.screens.admin.audit

import com.dogo.klotinecommercemvvm.ui.theme.Spacing
import com.dogo.klotinecommercemvvm.presentation.components.ButtonVariant
import com.dogo.klotinecommercemvvm.presentation.components.NeuButton
import com.dogo.klotinecommercemvvm.presentation.components.NeuChip
import com.dogo.klotinecommercemvvm.presentation.components.NeuSearchField
import com.dogo.klotinecommercemvvm.presentation.components.NeuTopBar
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.remember
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import com.dogo.klotinecommercemvvm.presentation.components.NeuWell
import com.google.gson.Gson
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavHostController
import com.dogo.klotinecommercemvvm.domain.model.AuditEntry
import com.dogo.klotinecommercemvvm.domain.useCase.store.AdminUseCases
import com.dogo.klotinecommercemvvm.domain.util.Resource
import com.dogo.klotinecommercemvvm.presentation.components.DefaultTopBar
import com.dogo.klotinecommercemvvm.presentation.components.NeuCard
import com.dogo.klotinecommercemvvm.presentation.components.ResourceView
import com.dogo.klotinecommercemvvm.presentation.screens.orders.components.formatOrderDate
import com.dogo.klotinecommercemvvm.ui.theme.AppTheme
import com.dogo.klotinecommercemvvm.ui.theme.Radius
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

val AuditEntities = linkedMapOf(null to "Todo", "PRODUCT" to "Productos", "CATEGORY" to "Categorías", "ORDER" to "Pedidos",
    "COUPON" to "Cupones", "USER" to "Usuarios", "SETTINGS" to "Ajustes", "RETURN" to "Devoluciones")

fun auditActionLabel(action: String) = when (action) {
    "CREATE" -> "creó"; "UPDATE" -> "modificó"; "DELETE" -> "eliminó"; "RESTORE" -> "restauró"
    "STATUS" -> "cambió estado de"; "STOCK" -> "ajustó stock de"; "ROLE" -> "cambió permisos de"
    "ACTIVATE" -> "activó"; "DEACTIVATE" -> "desactivó"; "LAUNCH" -> "lanzó"; "PICKUP" -> "entregó en tienda"
    "PICKUP_FAIL" -> "rechazó código de"; "REFUND" -> "reembolsó"; "APPROVE" -> "aprobó"; "REJECT" -> "rechazó"
    "DELETE_ACCOUNT" -> "eliminó la cuenta de"; else -> action.lowercase()
}

private val AuditEntitySingular = mapOf(
    "PRODUCT" to "producto", "CATEGORY" to "categoría", "ORDER" to "pedido", "COUPON" to "cupón", "USER" to "usuario",
    "SETTINGS" to "ajustes", "RETURN" to "devolución", "REVIEW" to "reseña", "PICKUP_POINT" to "punto de recogida"
)

@HiltViewModel
class AuditViewModel @Inject constructor(private val admin: AdminUseCases) : ViewModel() {
    var entries by mutableStateOf<Resource<List<AuditEntry>>?>(null)
        private set
    var entity by mutableStateOf<String?>(null)
        private set
    var actor by mutableStateOf("")
        private set
    private var page = 0
    var hasMore by mutableStateOf(false)
        private set
    private var job: Job? = null

    init { load() }

    fun load(reset: Boolean = true) = viewModelScope.launch {
        if (reset) { page = 0; entries = Resource.Loading }
        val r = admin.audit(entity, null, actor.ifBlank { null }, null, null, page)
        val previous = (entries as? Resource.Success)?.data.orEmpty().takeIf { !reset }.orEmpty()
        entries = if (r is Resource.Success) Resource.Success(previous + r.data) else r
        hasMore = r is Resource.Success && r.data.size == 50
    }

    fun more() { page++; load(reset = false) }
    fun onEntity(v: String?) { entity = v; load() }
    fun onActor(v: String) {
        actor = v
        job?.cancel()
        job = viewModelScope.launch { delay(350); load() }
    }
}

@Composable
fun AuditScreen(navController: NavHostController, vm: AuditViewModel = hiltViewModel()) {
    Scaffold(
        containerColor = AppTheme.colors.screen,
        topBar = { NeuTopBar(title = "Auditoría", subtitle = "Cambios hechos por administradores", onBack = { navController.popBackStack() }) }
    ) { padding ->
        Column(Modifier.padding(padding)) {
            NeuSearchField(vm.actor, vm::onActor, Modifier.fillMaxWidth().padding(horizontal = Spacing.screenH, vertical = Spacing.sm),
                placeholder = "Filtrar por correo de quien hizo el cambio")
            Row(Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = Spacing.screenH, vertical = Spacing.xs), horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                AuditEntities.forEach { (key, label) -> NeuChip(label, vm.entity == key, { vm.onEntity(key) }) }
            }
            ResourceView(vm.entries, PaddingValues(), "Sin registros", { vm.load() }) { list ->
                LazyColumn(contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(list, key = { it.id }) { AuditRow(it) }
                    if (vm.hasMore) item { NeuButton("Ver más", vm::more, Modifier.fillMaxWidth(), variant = ButtonVariant.Secondary) }
                }
            }
        }
    }
}

@Composable
private fun AuditRow(e: AuditEntry) {
    var open by rememberSaveable { mutableStateOf(false) }
    val colors = AppTheme.colors
    val changes = remember(e.id) { auditChanges(e.oldValues, e.newValues) }
    NeuCard(Modifier.fillMaxWidth().animateContentSize(), onClick = if (changes.isEmpty()) null else ({ open = !open })) {
        Text(
            "${auditActionLabel(e.action).replaceFirstChar { it.uppercase() }} ${AuditEntitySingular[e.entity] ?: e.entity.lowercase()} #${e.entityId}",
            fontWeight = FontWeight.SemiBold, color = colors.textPrimary
        )
        Text("${e.actor} · ${formatOrderDate(e.createdAt)}", style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
        if (changes.isNotEmpty() && !open) {
            Text("Ver ${changes.size} ${if (changes.size == 1) "cambio" else "cambios"}", style = MaterialTheme.typography.labelMedium, color = colors.primary,
                modifier = Modifier.padding(top = Spacing.xs))
        }
        if (open) {
            NeuWell(Modifier.fillMaxWidth().padding(top = Spacing.sm), contentPadding = PaddingValues(Spacing.md)) {
                changes.forEachIndexed { i, ch ->
                    if (i > 0) Spacer(Modifier.height(Spacing.sm))
                    Text(ch.label, style = MaterialTheme.typography.labelMedium, color = colors.textSecondary)
                    when {
                        ch.before == null -> Text(ch.after ?: "-", style = MaterialTheme.typography.bodyMedium, color = colors.textPrimary)
                        ch.after == null -> Text(ch.before, style = MaterialTheme.typography.bodyMedium, color = colors.danger)
                        else -> Text(
                            buildAnnotatedString {
                                withStyle(SpanStyle(color = colors.textTertiary, textDecoration = TextDecoration.LineThrough)) { append(ch.before) }
                                append("  →  ")
                                withStyle(SpanStyle(color = colors.success, fontWeight = FontWeight.SemiBold)) { append(ch.after) }
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textPrimary
                        )
                    }
                }
            }
        }
    }
}

private data class AuditChange(val label: String, val before: String?, val after: String?)

// nombres legibles de los campos que guarda el backend
private val AuditFieldLabels = mapOf(
    "name" to "Nombre", "description" to "Descripción", "price" to "Precio", "stock" to "Stock", "status" to "Estado",
    "id_category" to "Categoría", "image" to "Imagen", "image1" to "Imagen 1", "image2" to "Imagen 2", "code" to "Código",
    "discount" to "Descuento", "discount_type" to "Tipo de descuento", "value" to "Valor", "active" to "Activo",
    "roles" to "Permisos", "carrier" to "Transportadora", "tracking_number" to "Guía", "reason" to "Motivo", "note" to "Nota",
    "amount" to "Monto", "deleted" to "Eliminado", "general_tax_rate" to "IVA general", "tax_rate" to "IVA",
    "min_purchase" to "Compra mínima", "max_uses" to "Usos máximos", "starts_at" to "Inicio", "ends_at" to "Fin",
    "expires_at" to "Vence", "admin_reply" to "Respuesta", "comment_hidden" to "Comentario oculto", "order_id" to "Pedido",
    "launch_at" to "Lanzamiento", "phase" to "Fase", "address" to "Dirección", "comparison_price" to "Precio anterior"
)

private fun auditChanges(oldJson: String, newJson: String): List<AuditChange> {
    fun parse(json: String): Map<String, Any?> = runCatching {
        @Suppress("UNCHECKED_CAST")
        Gson().fromJson(json, Map::class.java) as Map<String, Any?>
    }.getOrNull().orEmpty()
    val old = parse(oldJson)
    val new = parse(newJson)
    return (old.keys + new.keys).distinct().filter { it != "id" && it != "created_at" && it != "updated_at" }.map { k ->
        AuditChange(
            label = AuditFieldLabels[k] ?: k.replace('_', ' ').replaceFirstChar { it.uppercase() },
            before = if (k in old) auditValue(old[k]) else null,
            after = if (k in new) auditValue(new[k]) else null
        )
    }
}

private fun auditValue(v: Any?): String = when (v) {
    null -> "vacío"
    is Boolean -> if (v) "Sí" else "No"
    is Double -> if (v % 1.0 == 0.0) v.toLong().toString() else v.toString()
    is List<*> -> v.joinToString(", ") { auditValue(it) }
    is Map<*, *> -> v.entries.joinToString(", ") { "${it.key}: ${auditValue(it.value)}" }
    else -> v.toString().ifBlank { "vacío" }
}
