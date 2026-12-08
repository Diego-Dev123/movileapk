package com.dogo.klotinecommercemvvm.presentation.screens.admin.offer

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import com.dogo.klotinecommercemvvm.domain.model.OfferConfig
import com.dogo.klotinecommercemvvm.domain.util.Resource
import com.dogo.klotinecommercemvvm.presentation.components.AppIcons
import com.dogo.klotinecommercemvvm.presentation.components.ButtonSize
import com.dogo.klotinecommercemvvm.presentation.components.ButtonVariant
import com.dogo.klotinecommercemvvm.presentation.components.NeuButton
import com.dogo.klotinecommercemvvm.presentation.components.NeuDateTimeField
import com.dogo.klotinecommercemvvm.presentation.components.NeuListRow
import com.dogo.klotinecommercemvvm.presentation.components.NeuSheet
import com.dogo.klotinecommercemvvm.presentation.components.NeuTextField
import com.dogo.klotinecommercemvvm.presentation.components.Tone
import com.dogo.klotinecommercemvvm.presentation.util.formatShortDateTime
import com.dogo.klotinecommercemvvm.presentation.util.parseServerDate
import com.dogo.klotinecommercemvvm.presentation.util.toServerDate
import com.dogo.klotinecommercemvvm.ui.theme.AppTheme
import com.dogo.klotinecommercemvvm.ui.theme.Spacing

/**
 * Estado del editor de oferta automática (producto o categoría). La oferta se aplica sola, sin código,
 * entre fechas opcionales; los cupones siguen funcionando aparte y se calculan sobre el precio rebajado.
 */
class OfferEditor(percent: Double?, startAt: String?, endAt: String?) {
    var percent by mutableStateOf(percent?.let { if (it % 1.0 == 0.0) it.toInt().toString() else it.toString() }.orEmpty())
    var start by mutableStateOf(parseServerDate(startAt))
    var end by mutableStateOf(parseServerDate(endAt))
    var visible by mutableStateOf(false)
    var saving by mutableStateOf(false)
    var hasSaved by mutableStateOf(percent != null)
        private set

    val percentValue: Double? get() = percent.toDoubleOrNull()?.takeIf { it > 0 && it <= 90 }

    val error: String?
        get() {
            val pct = percent.toDoubleOrNull()
            return when {
                percent.isBlank() && (start != null || end != null) -> "Indica el porcentaje de descuento"
                percent.isNotBlank() && (pct == null || pct <= 0 || pct > 90) -> "El descuento debe estar entre 1 y 90 %"
                start != null && end != null && end!! <= start!! -> "La oferta debe terminar después de empezar"
                end != null && end!! <= System.currentTimeMillis() -> "La fecha de fin ya pasó"
                else -> null
            }
        }

    val summary: String
        get() = when {
            percent.isBlank() -> "Sin oferta · se aplica sola, sin código"
            start != null && start!! > System.currentTimeMillis() -> "-$percent % desde ${formatShortDateTime(start!!)}"
            end != null -> "-$percent % hasta ${formatShortDateTime(end!!)}"
            else -> "-$percent % sin fecha de fin"
        }

    /** Ejecuta el guardado (remove = quitar la oferta) y devuelve el mensaje a mostrar (texto, esError). */
    suspend fun save(remove: Boolean, send: suspend (OfferConfig) -> Resource<*>): Pair<String, Boolean>? {
        if (saving || (!remove && error != null)) return null
        saving = true
        val config = if (remove || percent.isBlank()) OfferConfig()
        else OfferConfig(percent = percent.toDoubleOrNull(), startAt = start?.let(::toServerDate), endAt = end?.let(::toServerDate))
        val message = when (val r = send(config)) {
            is Resource.Success -> {
                visible = false
                hasSaved = config.percent != null
                if (config.percent == null) {
                    percent = ""; start = null; end = null
                    "Oferta quitada" to false
                } else "Oferta guardada: -$percent %" to false
            }
            is Resource.Failure -> r.message to true
            else -> null
        }
        saving = false
        return message
    }
}

@Composable
fun OfferRow(editor: OfferEditor) {
    NeuListRow(
        title = "Oferta automática",
        subtitle = editor.summary,
        icon = AppIcons.Offer,
        tone = Tone.Accent,
        onClick = { editor.visible = true }
    )
}

/** Hoja de edición; [preview] describe el precio resultante (o null si no aplica). */
@Composable
fun OfferSheet(editor: OfferEditor, note: String, preview: String?, onSave: () -> Unit, onRemove: () -> Unit) {
    val c = AppTheme.colors
    NeuSheet(onDismiss = { if (!editor.saving) editor.visible = false }, title = "Oferta automática") {
        Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
            Text(note, style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
            NeuTextField(editor.percent, { v -> editor.percent = v.filter { it.isDigit() || it == '.' } }, Modifier.fillMaxWidth(),
                label = "Descuento (%)", keyboardType = KeyboardType.Decimal, maxLength = 5)
            preview?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = c.success) }
            NeuDateTimeField("Inicio (vacío = desde ahora)", editor.start, { editor.start = it })
            NeuDateTimeField("Fin (vacío = hasta que la quites)", editor.end, { editor.end = it })
            editor.error?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = c.danger) }
            NeuButton(
                "Guardar oferta",
                onSave,
                Modifier.fillMaxWidth(),
                size = ButtonSize.Large,
                enabled = editor.error == null && editor.percent.isNotBlank(),
                loading = editor.saving
            )
            if (editor.hasSaved) {
                NeuButton("Quitar oferta", onRemove, Modifier.fillMaxWidth(), variant = ButtonVariant.Secondary, enabled = !editor.saving)
            }
        }
    }
}
