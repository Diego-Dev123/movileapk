package com.dogo.klotinecommercemvvm.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.dogo.klotinecommercemvvm.presentation.util.formatShortDateTime
import com.dogo.klotinecommercemvvm.ui.theme.AppTheme
import com.dogo.klotinecommercemvvm.ui.theme.NeuDepth
import com.dogo.klotinecommercemvvm.ui.theme.Radius
import java.util.Calendar
import java.util.TimeZone

/** Campo de fecha y hora: canal hundido; al tocarlo pide la fecha y luego la hora. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NeuDateTimeField(
    label: String,
    millis: Long?,
    onChange: (Long?) -> Unit,
    modifier: Modifier = Modifier,
    errorText: String? = null
) {
    val c = AppTheme.colors
    var step by remember { mutableStateOf(0) } // 0 cerrado, 1 fecha, 2 hora
    var pickedDay by remember { mutableStateOf<Long?>(null) }

    Column(modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, style = MaterialTheme.typography.labelLarge, color = if (errorText != null) c.danger else c.textSecondary,
            modifier = Modifier.padding(start = 6.dp))
        NeuSurface(
            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 52.dp),
            shape = Radius.md,
            depth = NeuDepth.Sunken,
            onClick = { step = 1 }
        ) {
            Row(Modifier.padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(Icons.Default.DateRange, null, Modifier.size(20.dp), tint = c.textTertiary)
                Text(
                    millis?.let(::formatShortDateTime) ?: "Sin fecha",
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (millis != null) c.textPrimary else c.textTertiary,
                    modifier = Modifier.weight(1f).padding(vertical = 14.dp)
                )
                if (millis != null) NeuIconButton(Icons.Default.Clear, "Quitar fecha", { onChange(null) }, size = 32.dp, depth = NeuDepth.Flat)
            }
        }
        errorText?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = c.danger, modifier = Modifier.padding(start = 6.dp)) }
    }

    if (step == 1) {
        // el DatePicker trabaja en UTC: se convierte el día local a medianoche UTC y de vuelta
        val initialUtc = millis?.let { localDayToUtc(it) }
        val dateState = rememberDatePickerState(initialSelectedDateMillis = initialUtc ?: localDayToUtc(System.currentTimeMillis()))
        DatePickerDialog(
            onDismissRequest = { step = 0 },
            confirmButton = {
                NeuTextAction("Siguiente", {
                    pickedDay = dateState.selectedDateMillis
                    step = if (pickedDay != null) 2 else 0
                })
            },
            dismissButton = { NeuTextAction("Cancelar", { step = 0 }, color = c.textSecondary) },
            colors = DatePickerDefaults.colors(containerColor = c.elevated),
            tonalElevation = 0.dp
        ) {
            DatePicker(state = dateState, colors = DatePickerDefaults.colors(containerColor = c.elevated))
        }
    }
    if (step == 2) {
        val cal = Calendar.getInstance().apply { millis?.let { timeInMillis = it } }
        val timeState = rememberTimePickerState(
            initialHour = if (millis != null) cal.get(Calendar.HOUR_OF_DAY) else 10,
            initialMinute = if (millis != null) cal.get(Calendar.MINUTE) else 0,
            is24Hour = false
        )
        NeuDialog(
            onDismiss = { step = 0 },
            title = "Hora",
            confirmText = "Listo",
            onConfirm = {
                val day = pickedDay ?: return@NeuDialog
                val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = day }
                val local = Calendar.getInstance().apply {
                    clear()
                    set(utc.get(Calendar.YEAR), utc.get(Calendar.MONTH), utc.get(Calendar.DAY_OF_MONTH), timeState.hour, timeState.minute, 0)
                }
                onChange(local.timeInMillis)
                step = 0
            }
        ) {
            TimePicker(state = timeState, colors = TimePickerDefaults.colors(clockDialColor = c.sunken))
        }
    }
}

private fun localDayToUtc(millis: Long): Long {
    val local = Calendar.getInstance().apply { timeInMillis = millis }
    return Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        clear()
        set(local.get(Calendar.YEAR), local.get(Calendar.MONTH), local.get(Calendar.DAY_OF_MONTH))
    }.timeInMillis
}
