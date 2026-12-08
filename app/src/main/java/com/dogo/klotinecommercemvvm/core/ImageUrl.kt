package com.dogo.klotinecommercemvvm.core


/** Tamaño pedido al backend: miniaturas WebP de /thumbs para listados y detalle, o el archivo original. */
enum class ImageVariant(internal val segment: String?) {
    Small("sm"),    // lado mayor 200 px: avatares, chat, filas pequeñas
    Medium("md"),   // 480 px: tarjetas de listados
    Large("lg"),    // 1080 px: pantallas de detalle
    Original(null)
}

object ImageUrl {

    /**
     * URL de la variante pedida. Solo cambia las imágenes servidas por nuestro backend en /uploads;
     * cualquier otra (CDN, archivo local, content://) se devuelve normalizada tal cual.
     */
    fun variant(url: String?, variant: ImageVariant, baseUrl: String = Config.BASE_URL): String? {
        val normalized = normalize(url, baseUrl) ?: return url
        val segment = variant.segment ?: return normalized
        val origin = baseUrl.trimEnd('/')
        val uploads = "$origin/uploads/"
        if (!normalized.startsWith(uploads)) return normalized
        return "$origin/thumbs/$segment/" + normalized.removePrefix(uploads)
    }

    private val MULTIPLE_SLASHES = Regex("/{2,}")
    private val IPV4 = Regex("""^(\d{1,3})\.(\d{1,3})\.(\d{1,3})\.(\d{1,3})$""")

    fun normalize(url: String?, baseUrl: String = Config.BASE_URL): String? {
        if (url.isNullOrBlank()) return url
        val value = url.trim()
        val parts = split(value) ?: return value

        val path = parts.path.replace(MULTIPLE_SLASHES, "/")
        val origin = repointedOrigin(parts, baseUrl) ?: parts.origin
        return origin + path + parts.suffix
    }

    /** Devuelve el origen de [baseUrl] solo si [parts] apunta a otra dirección local del mismo servicio. */
    private fun repointedOrigin(parts: UrlParts, baseUrl: String): String? {
        val base = split(baseUrl.trim()) ?: return null
        if (parts.host.equals(base.host, ignoreCase = true)) return null
        if (!isLocalHost(parts.host)) return null
        //solo se reapunta si es el mismo puerto: otro puerto podría ser un servicio distinto
        if (parts.port != base.port) return null
        return base.origin
    }

    internal fun isLocalHost(host: String): Boolean {
        val h = host.lowercase()
        if (h == "localhost" || h.endsWith(".local")) return true
        val match = IPV4.matchEntire(h) ?: return false
        val (a, b) = match.groupValues.drop(1).take(2).map { it.toInt() }
        return when {
            a == 127 || a == 10 -> true
            a == 192 && b == 168 -> true
            a == 172 && b in 16..31 -> true
            a == 169 && b == 254 -> true
            else -> false
        }
    }

    private class UrlParts(
        val origin: String,   // esquema://autoridad
        val host: String,
        val port: Int,
        val path: String,
        val suffix: String    // ?query y #fragmento tal cual
    )

    private fun split(value: String): UrlParts? {
        val scheme = when {
            value.startsWith("http://", ignoreCase = true) -> "http"
            value.startsWith("https://", ignoreCase = true) -> "https"
            else -> return null
        }
        val authorityStart = scheme.length + 3
        val authorityEnd = value.indexOfAny(charArrayOf('/', '?', '#'), authorityStart)
            .let { if (it < 0) value.length else it }
        val authority = value.substring(authorityStart, authorityEnd)
        if (authority.isEmpty()) return null

        val hostPort = authority.substringAfterLast('@')
        val host: String
        val explicitPort: String?
        if (hostPort.startsWith("[")) { // IPv6: [::1]:3000
            val close = hostPort.indexOf(']')
            if (close < 0) return null
            host = hostPort.substring(1, close)
            explicitPort = hostPort.substring(close + 1).removePrefix(":").ifEmpty { null }
        } else {
            host = hostPort.substringBeforeLast(':')
            explicitPort = hostPort.substringAfterLast(':', "").ifEmpty { null }
                ?.takeIf { hostPort.contains(':') }
        }
        if (host.isEmpty()) return null
        val port = explicitPort?.toIntOrNull() ?: if (scheme == "https") 443 else 80

        val pathEnd = value.indexOfAny(charArrayOf('?', '#'), authorityEnd)
            .let { if (it < 0) value.length else it }
        return UrlParts(
            origin = scheme + "://" + authority,
            host = host,
            port = port,
            path = value.substring(authorityEnd, pathEnd),
            suffix = value.substring(pathEnd)
        )
    }
}
