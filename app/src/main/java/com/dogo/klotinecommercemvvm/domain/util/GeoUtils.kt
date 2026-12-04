package com.dogo.klotinecommercemvvm.domain.util

import com.dogo.klotinecommercemvvm.domain.model.Department
import com.dogo.klotinecommercemvvm.domain.model.GeoPoint
import com.dogo.klotinecommercemvvm.domain.model.Municipality
import java.text.Normalizer
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.roundToLong
import kotlin.math.sin
import kotlin.math.sqrt

object GeoUtils {

    // Caja que contiene todo el territorio colombiano, incluido el archipiélago de San Andrés
    const val COLOMBIA_MIN_LAT = -4.3
    const val COLOMBIA_MAX_LAT = 13.6
    const val COLOMBIA_MIN_LNG = -82.0
    const val COLOMBIA_MAX_LNG = -66.8

    val COLOMBIA_CENTER = GeoPoint(4.5709, -74.2973)

    fun isInsideColombia(point: GeoPoint): Boolean =
        point.latitude in COLOMBIA_MIN_LAT..COLOMBIA_MAX_LAT &&
            point.longitude in COLOMBIA_MIN_LNG..COLOMBIA_MAX_LNG

    // 6 decimales ≈ 11 cm: más precisión no aporta y solo agranda la base de datos
    fun round(value: Double): Double = (value * 1_000_000).roundToLong() / 1_000_000.0

    fun GeoPoint.rounded(): GeoPoint = GeoPoint(round(latitude), round(longitude))

    fun Municipality.center(): GeoPoint = GeoPoint(lat, lng)

    fun Department.center(): GeoPoint = GeoPoint(
        municipalities.map { it.lat }.average(),
        municipalities.map { it.lng }.average()
    )

    // distancia en km entre dos puntos (fórmula de haversine)
    fun distanceKm(a: GeoPoint, b: GeoPoint): Double {
        val dLat = Math.toRadians(b.latitude - a.latitude)
        val dLng = Math.toRadians(b.longitude - a.longitude)
        val h = sin(dLat / 2).pow(2) +
            cos(Math.toRadians(a.latitude)) * cos(Math.toRadians(b.latitude)) * sin(dLng / 2).pow(2)
        return 2 * 6371.0 * asin(sqrt(h))
    }

    // "Bogotá, D.C." -> "bogota d c": para buscar y comparar nombres sin importar tildes, mayúsculas ni signos
    fun normalizeName(text: String): String =
        Normalizer.normalize(text, Normalizer.Form.NFD)
            .replace(Regex("\\p{Mn}+"), "")
            .lowercase()
            .replace(Regex("[^a-z0-9ñ ]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()

    // el geocodificador devuelve nombres como "Bogotá", "Narino" o "Cali"; DIVIPOLA usa "Bogotá, D.C.", "Nariño"
    // o "Santiago de Cali": se comparan sin tildes y aceptando el nombre corto
    fun findDepartment(departments: List<Department>, name: String?): Department? {
        val wanted = name?.let { normalizeName(it).removePrefix("departamento de ").removePrefix("departamento del ") }
        if (wanted.isNullOrBlank()) return null
        return departments.firstOrNull { normalizeName(it.name) == wanted }
            ?: departments.firstOrNull { normalizeName(it.name).startsWith("$wanted ") }
    }

    fun findMunicipality(department: Department?, name: String?): Municipality? {
        if (department == null || name.isNullOrBlank()) return null
        val wanted = normalizeName(name)
        val candidates = department.municipalities
        return candidates.firstOrNull { normalizeName(it.name) == wanted }
            ?: candidates.firstOrNull { normalizeName(it.name).startsWith("$wanted ") }
            ?: candidates.firstOrNull { normalizeName(it.name).endsWith(" $wanted") }
    }

    /**
     * Departamento y municipio de DIVIPOLA que corresponden a un resultado del geocodificador.
     * 1) por nombre dentro del departamento reconocido; 2) por nombre en todo el país, el más cercano al punto
     * (cubre "Bogotá", cuyo "departamento" llega como una región); 3) el municipio cuya cabecera está más cerca,
     * solo si está a pocos kilómetros. Si nada coincide, el municipio queda en null.
     */
    fun matchDivipola(
        departments: List<Department>,
        departmentName: String?,
        localityNames: List<String>,
        point: GeoPoint?
    ): Pair<Department?, Municipality?> {
        if (departments.isEmpty()) return null to null
        val department = findDepartment(departments, departmentName)
        val names = localityNames.map(::cleanLocality).filter { it.isNotBlank() }.distinct()

        names.firstNotNullOfOrNull { findMunicipality(department, it) }?.let { return department to it }

        val byName = departments.flatMap { d ->
            names.mapNotNull { name -> findMunicipality(d, name) }.map { d to it }
        }.distinctBy { it.second.code }
        if (byName.isNotEmpty()) {
            val best = if (point != null) byName.minBy { distanceKm(point, it.second.center()) } else byName.first()
            if (point == null || distanceKm(point, best.second.center()) <= MAX_NAME_MATCH_KM) return best
        }

        if (point != null) {
            val pool = department?.let { listOf(it) } ?: departments
            val nearest = pool.flatMap { d -> d.municipalities.map { d to it } }
                .minByOrNull { distanceKm(point, it.second.center()) }
            if (nearest != null && distanceKm(point, nearest.second.center()) <= MAX_NEAREST_KM) return nearest
        }
        return department to null
    }

    // "Perímetro Urbano Pasto" -> "Pasto"; "Cali ciudad" -> "Cali"
    private fun cleanLocality(name: String): String =
        name.trim()
            .replace(Regex("(?i)^(per[ií]metro urbano|zona urbana|cabecera municipal|casco urbano)( de)?\\s+"), "")
            .replace(Regex("(?i)\\s*(\\(zona urbana\\)|zona urbana|ciudad)$"), "")
            .trim()

    private const val MAX_NAME_MATCH_KM = 80.0
    private const val MAX_NEAREST_KM = 12.0
}
