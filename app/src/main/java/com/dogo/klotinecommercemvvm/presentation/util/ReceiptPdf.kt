package com.dogo.klotinecommercemvvm.presentation.util

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.dogo.klotinecommercemvvm.R
import com.dogo.klotinecommercemvvm.domain.model.Order
import com.dogo.klotinecommercemvvm.presentation.screens.orders.components.formatOrderDate
import java.io.File

// comprobante de pago en PDF (A4) a partir del pedido y el pago de Mercado Pago
object ReceiptPdf {

    private const val WIDTH = 595
    private const val HEIGHT = 842
    private const val MARGIN = 40f
    private const val RIGHT = WIDTH - MARGIN
    private const val FOOTER_TOP = HEIGHT - 110f

    // texto legal exigido: el comprobante no es factura electrónica
    const val LEGAL_NOTICE = "Este documento acredita el registro del pago correspondiente al pedido indicado. " +
            "No constituye una factura electrónica de venta ni sustituye los documentos tributarios exigidos por la DIAN"

    private val BRAND = 0xFF1E4E8C.toInt()
    private val INK = 0xFF1F2733.toInt()
    private val MUTED = 0xFF5E6B7A.toInt()
    private val RULE = 0xFFD5DBE3.toInt()
    private val BAND = 0xFFF1F4F8.toInt()
    private val WARN = 0xFFB45309.toInt()
    private val WARN_BG = 0xFFFFF4E0.toInt()

    // número del comprobante a partir del pedido (estable: el mismo pedido siempre da el mismo número)
    fun number(order: Order): String = "CP-" + order.id.toString().padStart(6, '0')

    /** Solo para pagos confirmados; si no, lanza IllegalStateException. */
    fun create(context: Context, order: Order): File {
        check(order.hasConfirmedPayment) { "El pago del pedido aún no está confirmado" }
        val payment = order.payment!!
        val document = PdfDocument()
        var pageNumber = 1
        var page = document.startPage(PdfDocument.PageInfo.Builder(WIDTH, HEIGHT, pageNumber).create())
        var canvas = page.canvas

        val brand = paint(18f, bold = true, color = BRAND)
        val h1 = paint(15f, bold = true, color = INK)
        val bold = paint(9.5f, bold = true, color = INK)
        val normal = paint(9.5f, color = INK)
        val muted = paint(8.5f, color = MUTED)
        val rule = Paint().apply { color = RULE; strokeWidth = 0.8f }
        val band = Paint().apply { color = BAND; style = Paint.Style.FILL }

        fun header(c: android.graphics.Canvas) {
            c.drawRect(0f, 0f, WIDTH.toFloat(), 96f, band)
            c.drawText(context.getString(R.string.app_name), MARGIN, 44f, brand)
            c.drawText("Tienda en línea", MARGIN, 60f, muted)
            drawRight(c, "COMPROBANTE DE PAGO", RIGHT, 42f, h1)
            drawRight(c, "N.° " + number(order), RIGHT, 60f, bold)
            drawRight(c, "Emitido: " + formatOrderDate(payment.dateApproved ?: order.paidAt), RIGHT, 74f, muted)
            if (payment.isTest) {
                val w = Paint().apply { color = WARN_BG; style = Paint.Style.FILL }
                c.drawRect(MARGIN, 104f, RIGHT, 124f, w)
                c.drawText("TRANSACCIÓN DE PRUEBA · Pago simulado en el entorno de pruebas de Mercado Pago, sin valor comercial",
                    MARGIN + 8f, 117.5f, paint(8.5f, bold = true, color = WARN))
            }
        }

        fun footer(c: android.graphics.Canvas, n: Int) {
            c.drawLine(MARGIN, FOOTER_TOP, RIGHT, FOOTER_TOP, rule)
            var fy = FOOTER_TOP + 16f
            for (l in wrap(LEGAL_NOTICE, muted, RIGHT - MARGIN)) {
                c.drawText(l, MARGIN, fy, muted)
                fy += 12f
            }
            fy += 6f
            c.drawText("Referencia de pago Mercado Pago: ${payment.mpPaymentId ?: "-"} · Pedido #${order.id}", MARGIN, fy, muted)
            drawRight(c, "Página $n", RIGHT, fy, muted)
        }

        header(canvas)
        var y = if (payment.isTest) 150f else 128f

        // cliente | entrega
        canvas.drawText("CLIENTE", MARGIN, y, bold)
        canvas.drawText(if (order.isPickup) "RECOGIDA EN TIENDA" else "ENTREGA", 310f, y, bold)
        y += 15f
        val client = order.client
        val left = listOfNotNull(client?.fullName?.ifBlank { null }, client?.email, client?.phone?.let { "Tel. $it" })
        val right = if (order.isPickup) listOfNotNull(
            order.pickupPoint?.name, order.pickupPoint?.address,
            order.pickupPoint?.city
        ) else listOfNotNull(
            order.address?.address,
            order.address?.neighborhood,
            listOfNotNull(order.address?.municipality, order.address?.department).joinToString(", ").ifBlank { null }
        )
        for (i in 0 until maxOf(left.size, right.size, 1)) {
            left.getOrNull(i)?.let { canvas.drawText(clip(it, 46), MARGIN, y, normal) }
            right.getOrNull(i)?.let { canvas.drawText(clip(it, 46), 310f, y, normal) }
            y += 13f
        }
        y += 4f
        canvas.drawText("Pedido #${order.id} · creado ${formatOrderDate(order.createdAt)}", MARGIN, y, muted)

        // tabla de productos
        val cols = floatArrayOf(MARGIN, 300f, 345f, 425f, 470f)
        fun tableHeader(c: android.graphics.Canvas, top: Float): Float {
            c.drawRect(MARGIN, top - 11f, RIGHT, top + 6f, band)
            c.drawText("Producto", cols[0] + 6f, top, bold)
            drawRight(c, "Cant.", cols[2] - 8f, top, bold)
            drawRight(c, "Precio unit.", cols[3] - 6f, top, bold)
            drawRight(c, "IVA", cols[4] - 6f, top, bold)
            drawRight(c, "Total", RIGHT - 6f, top, bold)
            return top + 20f
        }
        y = tableHeader(canvas, y + 26f)
        for (item in order.products.orEmpty()) {
            if (y > FOOTER_TOP - 40f) {
                footer(canvas, pageNumber)
                document.finishPage(page)
                pageNumber++
                page = document.startPage(PdfDocument.PageInfo.Builder(WIDTH, HEIGHT, pageNumber).create())
                canvas = page.canvas
                header(canvas)
                y = tableHeader(canvas, if (payment.isTest) 150f else 128f)
            }
            val qty = item.quantity ?: 0
            canvas.drawText(clip(item.product?.name ?: "Producto", 48), cols[0] + 6f, y, normal)
            drawRight(canvas, qty.toString(), cols[2] - 8f, y, normal)
            drawRight(canvas, formatPrice(item.unitPrice), cols[3] - 6f, y, normal)
            drawRight(canvas, item.taxRate?.let { formatRate(it) } ?: "-", cols[4] - 6f, y, normal)
            drawRight(canvas, formatPrice(item.unitPrice * qty), RIGHT - 6f, y, normal)
            y += 6f
            canvas.drawLine(MARGIN, y, RIGHT, y, rule)
            y += 13f
        }

        // totales
        if (y > FOOTER_TOP - 170f) {
            footer(canvas, pageNumber)
            document.finishPage(page)
            pageNumber++
            page = document.startPage(PdfDocument.PageInfo.Builder(WIDTH, HEIGHT, pageNumber).create())
            canvas = page.canvas
            header(canvas)
            y = if (payment.isTest) 150f else 128f
        }
        y += 6f
        val labelX = 330f
        fun total(label: String, value: String, p: Paint = normal) {
            canvas.drawText(label, labelX, y, p)
            drawRight(canvas, value, RIGHT - 6f, y, p)
            y += 15f
        }
        // subtotal e IVA ya vienen con el descuento repartido: productos (IVA incl.) - descuento = total
        val discount = order.discountTotal ?: 0.0
        if (discount > 0) {
            total("Productos (IVA incl.)", formatPrice(order.totalValue + discount))
            total("Descuento" + (order.couponCode?.let { " ($it)" } ?: ""), "- " + formatPrice(discount))
        }
        if (order.subtotal != null) {
            total("Base gravable", formatPrice(order.subtotal))
            total("IVA incluido", formatPrice(order.taxTotal ?: 0.0))
        }
        canvas.drawLine(labelX, y - 9f, RIGHT, y - 9f, rule)
        y += 2f
        total("TOTAL PAGADO", formatPrice(payment.amount ?: order.totalValue) + " " + (payment.currency ?: "COP"), paint(11f, bold = true, color = INK))
        val refunded = order.refundedTotal ?: payment.amountRefunded ?: 0.0
        if (refunded > 0) {
            total("Reembolsado", "- " + formatPrice(refunded))
            total("Neto", formatPrice((payment.amount ?: order.totalValue) - refunded), bold)
        }

        // datos del pago
        y += 16f
        canvas.drawText("DATOS DEL PAGO", MARGIN, y, bold)
        y += 15f
        val rows = listOfNotNull(
            "Referencia (N.° de operación)" to (payment.mpPaymentId?.toString() ?: "-"),
            "Estado" to payment.statusLabel,
            "Medio de pago" to payment.methodLabel,
            payment.installments?.takeIf { it > 1 }?.let { "Cuotas" to it.toString() },
            "Fecha de aprobación" to formatOrderDate(payment.dateApproved ?: order.paidAt),
            payment.payerEmail?.let { "Correo del pagador" to it },
            "Procesador" to "Mercado Pago"
        )
        for ((label, value) in rows) {
            canvas.drawText(label, MARGIN, y, muted)
            canvas.drawText(clip(value, 60), 200f, y, normal)
            y += 13f
        }

        footer(canvas, pageNumber)
        document.finishPage(page)
        val dir = File(context.cacheDir, "receipts").apply { mkdirs() }
        val file = File(dir, "comprobante_${number(order)}.pdf")
        file.outputStream().use { document.writeTo(it) }
        document.close()
        return file
    }

    private fun drawRight(c: android.graphics.Canvas, text: String, right: Float, y: Float, p: Paint) {
        c.drawText(text, right - p.measureText(text), y, p)
    }

    private fun formatRate(rate: Double): String {
        val pct = if (rate <= 1.0) rate * 100 else rate
        return if (pct % 1.0 == 0.0) "${pct.toInt()}%" else "%.1f%%".format(pct)
    }

    // corta el texto en líneas que caben en [width]
    private fun wrap(text: String, p: Paint, width: Float): List<String> {
        val lines = mutableListOf<String>()
        var current = ""
        for (word in text.split(" ")) {
            val candidate = if (current.isEmpty()) word else "$current $word"
            if (p.measureText(candidate) > width && current.isNotEmpty()) {
                lines += current
                current = word
            } else current = candidate
        }
        if (current.isNotEmpty()) lines += current
        return lines
    }

    // copia el PDF a Descargas/Dievapp (Android 10+); en versiones viejas devuelve false y se comparte
    fun saveToDownloads(context: Context, file: File): Boolean {
        if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.Q) return false
        val resolver = context.contentResolver
        val values = android.content.ContentValues().apply {
            put(android.provider.MediaStore.Downloads.DISPLAY_NAME, file.name)
            put(android.provider.MediaStore.Downloads.MIME_TYPE, "application/pdf")
            put(android.provider.MediaStore.Downloads.RELATIVE_PATH, "Download/Dievapp")
        }
        val uri = resolver.insert(android.provider.MediaStore.Downloads.EXTERNAL_CONTENT_URI, values) ?: return false
        resolver.openOutputStream(uri)?.use { out -> file.inputStream().use { it.copyTo(out) } } ?: return false
        return true
    }

    // abre el menú de compartir (WhatsApp, Drive, guardar en archivos...)
    fun share(context: Context, file: File) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Comprobante de pago").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    private fun paint(size: Float, bold: Boolean = false, color: Int = Color.BLACK) = Paint().apply {
        textSize = size
        this.color = color
        isAntiAlias = true
        typeface = if (bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
    }

    private fun clip(text: String, max: Int) = if (text.length <= max) text else text.take(max - 1) + "…"
}
