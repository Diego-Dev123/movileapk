package com.dogo.klotinecommercemvvm.presentation.screens.orders.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.dogo.klotinecommercemvvm.domain.model.OrderStatus
import com.dogo.klotinecommercemvvm.presentation.components.StatusBadge
import com.dogo.klotinecommercemvvm.presentation.components.Tone
import com.dogo.klotinecommercemvvm.presentation.util.formatDeletedAt


// tono semántico de cada estado (los colores salen del tema claro/oscuro)
fun OrderStatus.tone(): Tone = when (this) {
    OrderStatus.PENDIENTE_PAGO -> Tone.Warning
    OrderStatus.EMPACANDO, OrderStatus.DESCONOCIDO -> Tone.Info
    OrderStatus.EN_CAMINO -> Tone.Accent
    OrderStatus.LISTO_RECOGER -> Tone.Brand
    OrderStatus.ENTREGADO -> Tone.Success
    OrderStatus.REEMBOLSADO -> Tone.Danger
    OrderStatus.CANCELADO -> Tone.Neutral
}

@Composable
fun OrderStatusChip(status: OrderStatus, modifier: Modifier = Modifier) {
    StatusBadge(status.label, status.tone(), modifier)
}

// QR en blanco y negro (siempre sobre blanco para que cualquier lector lo lea, también en tema oscuro)
fun qrBitmap(content: String, size: Int = 640): android.graphics.Bitmap {
    val matrix = com.google.zxing.qrcode.QRCodeWriter().encode(
        content, com.google.zxing.BarcodeFormat.QR_CODE, size, size,
        mapOf(com.google.zxing.EncodeHintType.MARGIN to 1)
    )
    val pixels = IntArray(size * size) { i -> if (matrix[i % size, i / size]) android.graphics.Color.BLACK else android.graphics.Color.WHITE }
    return android.graphics.Bitmap.createBitmap(pixels, size, size, android.graphics.Bitmap.Config.RGB_565)
}

// "2026-12-06T10:15:00" -> "06/12/2026 10:15"
fun formatOrderDate(raw: String?): String = if (raw.isNullOrBlank()) "-" else formatDeletedAt(raw)

// transportadoras habituales en Colombia y su página de rastreo
object Carriers {
    const val OTHER = "Otra"

    val names = listOf("Interrapidísimo", "Servientrega", "Coordinadora", "Envía", "TCC", "Deprisa", OTHER)

    private val trackingPages = mapOf(
        "interrapidísimo" to "https://www.interrapidisimo.com/sigue-tu-envio/",
        "servientrega" to "https://www.servientrega.com/wps/portal/rastreo-envio",
        "coordinadora" to "https://coordinadora.com/rastreo/rastreo-de-guia/",
        "envía" to "https://envia.co/",
        "tcc" to "https://tcc.com.co/courier/mensajeria/rastrear-envio/",
        "deprisa" to "https://www.deprisa.com/rastreo"
    )

    // si no se conoce la transportadora se busca en Google
    fun trackingUrl(carrier: String, guide: String): String =
        trackingPages[carrier.trim().lowercase()]
            ?: "https://www.google.com/search?q=" + java.net.URLEncoder.encode("rastrear guía $carrier $guide", "UTF-8")
}

// "DIEVAPP:PICKUP:<pedido>:<código>" -> (pedido, código)
fun parsePickupPayload(raw: String?): Pair<Long, String>? {
    val parts = raw?.trim()?.split(":") ?: return null
    if (parts.size != 4 || parts[0] != "DIEVAPP" || parts[1] != "PICKUP") return null
    val id = parts[2].toLongOrNull() ?: return null
    return id to parts[3]
}

// opciones del lector de QR (solo QR, sin pitido, vertical)
fun pickupScanOptions(): com.journeyapps.barcodescanner.ScanOptions =
    com.journeyapps.barcodescanner.ScanOptions()
        .setDesiredBarcodeFormats(com.journeyapps.barcodescanner.ScanOptions.QR_CODE)
        .setPrompt("Apunta al código QR del cliente")
        .setBeepEnabled(false)
        .setOrientationLocked(true)
