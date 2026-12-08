package com.dogo.klotinecommercemvvm.presentation.screens.admin.reports

import com.dogo.klotinecommercemvvm.presentation.components.AppIcons
import com.dogo.klotinecommercemvvm.presentation.components.ButtonSize
import com.dogo.klotinecommercemvvm.presentation.components.ButtonVariant
import com.dogo.klotinecommercemvvm.presentation.components.NeuButton
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import com.dogo.klotinecommercemvvm.presentation.components.KeyValueRow
import com.dogo.klotinecommercemvvm.presentation.components.NeuDivider
import com.dogo.klotinecommercemvvm.presentation.components.NeuTopBar
import com.dogo.klotinecommercemvvm.presentation.components.NeuWell
import com.dogo.klotinecommercemvvm.presentation.components.StatusBadge
import com.dogo.klotinecommercemvvm.presentation.components.SkeletonDetail
import com.dogo.klotinecommercemvvm.presentation.components.Tone
import com.dogo.klotinecommercemvvm.ui.theme.NeuDepth
import com.dogo.klotinecommercemvvm.ui.theme.Radius
import com.dogo.klotinecommercemvvm.ui.theme.Spacing
import com.dogo.klotinecommercemvvm.ui.theme.neumorphic
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.dogo.klotinecommercemvvm.domain.model.ReportPoint
import com.dogo.klotinecommercemvvm.domain.model.ReportSummary
import com.dogo.klotinecommercemvvm.domain.util.Resource
import com.dogo.klotinecommercemvvm.presentation.components.DefaultTopBar
import com.dogo.klotinecommercemvvm.presentation.components.ErrorStateView
import com.dogo.klotinecommercemvvm.presentation.components.LocalAppMessenger
import com.dogo.klotinecommercemvvm.presentation.components.MessageType
import com.dogo.klotinecommercemvvm.presentation.components.NeuCard
import com.dogo.klotinecommercemvvm.presentation.components.NeuSegmented
import com.dogo.klotinecommercemvvm.presentation.util.formatPrice
import com.dogo.klotinecommercemvvm.ui.theme.AppTheme

@Composable
fun ReportsScreen(navController: NavHostController, vm: ReportsViewModel = hiltViewModel()) {
    val messenger = LocalAppMessenger.current
    LaunchedEffect(Unit) { vm.messages.collect { (m, ok) -> messenger.show(m, if (ok) MessageType.Success else MessageType.Error) } }
    Scaffold(
        containerColor = AppTheme.colors.screen,
        topBar = { NeuTopBar(title = "Reportes", subtitle = "Ventas, ganancia y productos", onBack = { navController.popBackStack() }) }
    ) { padding ->
        LazyColumn(
            Modifier.padding(padding),
            contentPadding = PaddingValues(horizontal = Spacing.screenH, vertical = Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.lg)
        ) {
            // filtros en una sola fila sobre las cifras
            item { NeuSegmented(ReportRange.entries, vm.range, { it.label }, vm::onRange) }
            when (val r = vm.report) {
                null, Resource.Loading -> item { SkeletonDetail() }
                is Resource.Failure -> item { ErrorStateView(r.message, { vm.load() }) }
                is Resource.Success -> report(r.data, vm)
            }
        }
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.report(r: ReportSummary, vm: ReportsViewModel) {
    // cifra principal: ingresos del periodo, con ganancia y pedidos al lado
    item {
        val c = AppTheme.colors
        NeuCard(Modifier.fillMaxWidth(), shape = Radius.lg) {
            Text("Ingresos del periodo", style = MaterialTheme.typography.labelLarge, color = c.textSecondary)
            Text(formatPrice(r.revenue), style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold, color = c.textPrimary, maxLines = 1)
            Spacer(Modifier.height(Spacing.md))
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                MiniStat("Ganancia", formatPrice(r.profit), Modifier.weight(1f), if (r.profit < 0) c.danger else c.success)
                MiniStat("Pedidos", r.orders.toString(), Modifier.weight(1f))
                MiniStat("Ticket prom.", formatPrice(r.averageTicket), Modifier.weight(1f))
            }
        }
    }
    if (r.missingCostLines > 0) item {
        NeuWell(Modifier.fillMaxWidth(), contentPadding = PaddingValues(Spacing.md)) {
            StatusBadge("Ganancia aproximada", Tone.Warning)
            Text("${r.missingCostLines} ventas no tienen costo registrado. Agrega el costo en cada producto para ver la ganancia real.",
                style = MaterialTheme.typography.bodySmall, color = AppTheme.colors.textSecondary, modifier = Modifier.padding(top = 6.dp))
        }
    }
    item {
        NeuCard(Modifier.fillMaxWidth()) {
            Text("Ingresos por ${if ((r.series.firstOrNull()?.label?.length ?: 10) == 7) "mes" else "día"}",
                style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = AppTheme.colors.textPrimary)
            if (r.series.isEmpty()) Text("Sin ventas en el periodo", style = MaterialTheme.typography.bodySmall, color = AppTheme.colors.textSecondary)
            RevenueBars(r.series)
        }
    }
    // desglose contable en filas, más fácil de leer que diez tarjetas sueltas
    item {
        NeuCard(Modifier.fillMaxWidth()) {
            Text("Desglose", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = AppTheme.colors.textPrimary)
            Spacer(Modifier.height(Spacing.sm))
            KeyValueRow("Ventas sin IVA", formatPrice(r.netSales))
            KeyValueRow("IVA", formatPrice(r.tax))
            KeyValueRow("Descuentos", "- " + formatPrice(r.discounts))
            KeyValueRow("Reembolsos", "- " + formatPrice(r.refunds))
            KeyValueRow("Costos", "- " + formatPrice(r.costs))
            NeuDivider(Modifier.padding(vertical = 6.dp))
            KeyValueRow("Unidades vendidas", r.units.toString())
            KeyValueRow("Ganancia", formatPrice(r.profit), emphasize = true, valueColor = if (r.profit < 0) AppTheme.colors.danger else AppTheme.colors.success)
        }
    }
    item {
        val c = AppTheme.colors
        NeuCard(Modifier.fillMaxWidth()) {
            Text("Más vendidos", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = c.textPrimary)
            if (r.topProducts.isEmpty()) Text("Sin ventas en el periodo", style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
            val maxRevenue = r.topProducts.maxOfOrNull { it.revenue }?.takeIf { it > 0 } ?: 1.0
            r.topProducts.forEachIndexed { i, p ->
                Column(Modifier.fillMaxWidth().padding(top = Spacing.md)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("${i + 1}. ${p.name ?: "Producto"}", Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium,
                            color = c.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("${p.units} u · ${formatPrice(p.revenue)}", style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                    }
                    // barra proporcional en una pista hundida
                    Box(Modifier.fillMaxWidth().padding(top = 6.dp).height(8.dp).neumorphic(c, Radius.pill, NeuDepth.Inset(2.dp))) {
                        Box(
                            Modifier.fillMaxWidth((p.revenue / maxRevenue).toFloat().coerceIn(0.03f, 1f)).height(8.dp)
                                .background(c.primary, Radius.pill)
                        )
                    }
                }
            }
        }
    }
    item {
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
            NeuButton("Exportar PDF", { vm.exportPdf() }, Modifier.weight(1f), variant = ButtonVariant.Secondary, size = ButtonSize.Medium,
                icon = AppIcons.Download, loading = vm.exporting)
            NeuButton("Exportar Excel", { vm.exportExcel() }, Modifier.weight(1f), variant = ButtonVariant.Secondary, size = ButtonSize.Medium,
                icon = AppIcons.Download, enabled = !vm.exporting)
        }
    }
}

@Composable
private fun MiniStat(label: String, value: String, modifier: Modifier, valueColor: Color = AppTheme.colors.textPrimary) {
    NeuWell(modifier, contentPadding = PaddingValues(horizontal = Spacing.sm, vertical = Spacing.sm)) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = AppTheme.colors.textSecondary, maxLines = 1)
        Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = valueColor, maxLines = 1,
            overflow = TextOverflow.Ellipsis)
    }
}

// barras de una serie: color primario, extremo superior redondeado, separación de 2dp, toque para ver el valor
@Composable
private fun RevenueBars(points: List<ReportPoint>) {
    if (points.isEmpty()) return
    var selected by remember(points) { mutableStateOf<Int?>(null) }
    val primary = MaterialTheme.colorScheme.primary
    val grid = AppTheme.colors.textSecondary.copy(alpha = 0.18f)
    val max = points.maxOf { it.revenue }.takeIf { it > 0 } ?: 1.0
    val label = selected?.let { points[it] }
    Text(
        label?.let { "${it.label}: ${formatPrice(it.revenue)} · ${it.orders} pedidos" } ?: "Máximo ${formatPrice(max)} · toca una barra",
        fontSize = 12.sp, color = AppTheme.colors.textSecondary, modifier = Modifier.padding(vertical = 6.dp)
    )
    Canvas(
        Modifier
            .fillMaxWidth()
            .height(160.dp)
            .semantics { contentDescription = "Gráfico de ingresos, ${points.size} periodos, máximo ${formatPrice(max)}" }
            .pointerInput(points) {
                detectTapGestures { o ->
                    val slot = size.width / points.size
                    selected = (o.x / slot).toInt().coerceIn(0, points.lastIndex)
                }
            }
    ) {
        val slot = size.width / points.size
        val gap = 2.dp.toPx()
        val radius = 4.dp.toPx().coerceAtMost((slot - gap) / 2)
        // guías discretas a 50 % y 100 %
        listOf(0f, 0.5f).forEach { f -> drawLine(grid, Offset(0f, size.height * f), Offset(size.width, size.height * f), 1f) }
        drawLine(grid.copy(alpha = 0.5f), Offset(0f, size.height), Offset(size.width, size.height), 1.5f)
        points.forEachIndexed { i, p ->
            val h = (p.revenue / max * size.height).toFloat()
            if (h <= 0f) return@forEachIndexed
            val left = i * slot + gap / 2
            val w = (slot - gap).coerceAtLeast(1f)
            val top = size.height - h
            val alpha = if (selected == null || selected == i) 1f else 0.45f
            // solo las esquinas superiores redondeadas; la base queda recta sobre el eje
            val path = Path().apply {
                addRoundRect(androidx.compose.ui.geometry.RoundRect(left, top, left + w, size.height,
                    topLeftCornerRadius = CornerRadius(radius), topRightCornerRadius = CornerRadius(radius)))
            }
            drawPath(path, primary.copy(alpha = alpha))
        }
        selected?.let { i ->
            drawRect(primary, Offset(i * slot, 0f), Size(slot, size.height), style = Stroke(1f), alpha = 0.3f)
        }
    }
}
