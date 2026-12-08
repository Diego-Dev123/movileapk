package com.dogo.klotinecommercemvvm.presentation.screens.admin.reports

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dogo.klotinecommercemvvm.domain.model.ReportSummary
import com.dogo.klotinecommercemvvm.domain.useCase.store.AdminUseCases
import com.dogo.klotinecommercemvvm.domain.util.Resource
import com.dogo.klotinecommercemvvm.presentation.util.Downloads
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import javax.inject.Inject

enum class ReportRange(val label: String) { D7("7 días"), D30("30 días"), MES("Este mes"), ANIO("Este año") }

@HiltViewModel
class ReportsViewModel @Inject constructor(
    private val admin: AdminUseCases,
    @ApplicationContext private val context: Context
) : ViewModel() {

    var range by mutableStateOf(ReportRange.D30)
        private set
    var report by mutableStateOf<Resource<ReportSummary>?>(null)
        private set
    var exporting by mutableStateOf(false)
        private set
    private val _messages = Channel<Pair<String, Boolean>>(Channel.BUFFERED)
    val messages = _messages.receiveAsFlow()

    init { load() }

    private fun dates(): Pair<String, String> {
        val today = LocalDate.now()
        val from = when (range) {
            ReportRange.D7 -> today.minusDays(6)
            ReportRange.D30 -> today.minusDays(29)
            ReportRange.MES -> today.withDayOfMonth(1)
            ReportRange.ANIO -> today.withDayOfYear(1)
        }
        return from.toString() to today.toString()
    }

    fun onRange(value: ReportRange) { range = value; load() }

    fun load() = viewModelScope.launch {
        report = Resource.Loading
        val (from, to) = dates()
        report = admin.report(from, to)
    }

    fun exportExcel() = viewModelScope.launch {
        exporting = true
        val (from, to) = dates()
        when (val r = admin.exportExcel(from, to)) {
            is Resource.Success -> runCatching {
                withContext(Dispatchers.IO) {
                    Downloads.save(context, "reporte-$from-a-$to.xlsx",
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", r.data)
                }
            }.onSuccess { _messages.send("Excel guardado en $it" to true) }
                .onFailure { _messages.send("No se pudo guardar el Excel" to false) }
            is Resource.Failure -> _messages.send(r.message to false)
            else -> Unit
        }
        exporting = false
    }

    fun exportPdf() = viewModelScope.launch {
        val data = (report as? Resource.Success)?.data ?: return@launch
        exporting = true
        runCatching {
            withContext(Dispatchers.IO) {
                Downloads.save(context, "reporte-${data.from}-a-${data.to}.pdf", "application/pdf", ReportPdf.build(data))
            }
        }.onSuccess { _messages.send("PDF guardado en $it" to true) }
            .onFailure { _messages.send("No se pudo generar el PDF" to false) }
        exporting = false
    }
}
