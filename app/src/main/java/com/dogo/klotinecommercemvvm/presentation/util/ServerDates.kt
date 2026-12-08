package com.dogo.klotinecommercemvvm.presentation.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// el backend usa hora local de la tienda sin zona ("2026-12-06T10:15:00")
private const val SERVER_PATTERN = "yyyy-MM-dd'T'HH:mm:ss"

fun parseServerDate(raw: String?): Long? {
    if (raw.isNullOrBlank()) return null
    val clean = raw.trim().replace(' ', 'T').replace(Regex("""\.\d+"""), "").take(19)
    return try {
        SimpleDateFormat(SERVER_PATTERN, Locale.US).apply { isLenient = false }.parse(clean)?.time
    } catch (e: Exception) {
        null
    }
}

fun toServerDate(millis: Long): String = SimpleDateFormat(SERVER_PATTERN, Locale.US).format(Date(millis))

fun formatShortDateTime(millis: Long): String =
    SimpleDateFormat("d MMM yyyy, h:mm a", Locale.forLanguageTag("es-CO")).format(Date(millis))

// "3 d 04:12:09" / "04:12:09"
fun formatCountdown(remainingMs: Long): String {
    val total = (remainingMs / 1000).coerceAtLeast(0)
    val days = total / 86_400
    val h = (total % 86_400) / 3600
    val m = (total % 3600) / 60
    val s = total % 60
    val clock = "%02d:%02d:%02d".format(h, m, s)
    return if (days > 0) "$days d $clock" else clock
}
