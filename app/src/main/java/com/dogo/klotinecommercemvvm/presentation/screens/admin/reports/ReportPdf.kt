package com.dogo.klotinecommercemvvm.presentation.screens.admin.reports

import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.dogo.klotinecommercemvvm.domain.model.ReportSummary
import com.dogo.klotinecommercemvvm.presentation.util.formatPrice
import java.io.ByteArrayOutputStream

// PDF del reporte (A4) armado en el celular con las mismas cifras del backend
object ReportPdf {
    fun build(r: ReportSummary): ByteArray {
        val doc = PdfDocument()
        val page = doc.startPage(PdfDocument.PageInfo.Builder(595, 842, 1).create())
        val c = page.canvas
        val title = Paint().apply { textSize = 20f; typeface = Typeface.DEFAULT_BOLD }
        val text = Paint().apply { textSize = 12f }
        val bold = Paint().apply { textSize = 12f; typeface = Typeface.DEFAULT_BOLD }
        var y = 60f
        c.drawText("Reporte de ventas", 40f, y, title); y += 22
        c.drawText("Del ${r.from} al ${r.to}", 40f, y, text); y += 30
        listOf(
            "Ingresos (con IVA)" to formatPrice(r.revenue),
            "Ventas netas (sin IVA)" to formatPrice(r.netSales),
            "IVA" to formatPrice(r.tax),
            "Descuentos" to formatPrice(r.discounts),
            "Costos" to formatPrice(r.costs),
            "Reembolsos" to formatPrice(r.refunds),
            "Ganancia" to formatPrice(r.profit),
            "Pedidos" to r.orders.toString(),
            "Unidades vendidas" to r.units.toString(),
            "Ticket promedio" to formatPrice(r.averageTicket)
        ).forEach { (k, v) ->
            c.drawText(k, 40f, y, text); c.drawText(v, 360f, y, bold); y += 20
        }
        if (r.missingCostLines > 0) {
            y += 6; c.drawText("* ${r.missingCostLines} líneas sin costo registrado: la ganancia es aproximada", 40f, y, text); y += 20
        }
        y += 16
        c.drawText("Productos más vendidos", 40f, y, bold); y += 20
        r.topProducts.forEachIndexed { i, p ->
            if (y > 800) return@forEachIndexed
            c.drawText("${i + 1}. ${(p.name ?: "").take(45)}", 40f, y, text)
            c.drawText("${p.units} u", 330f, y, text)
            c.drawText(formatPrice(p.revenue), 420f, y, text)
            y += 18
        }
        doc.finishPage(page)
        return ByteArrayOutputStream().also { doc.writeTo(it); doc.close() }.toByteArray()
    }
}
