package com.dogo.klotinecommercemvvm.domain.model

import com.google.gson.annotations.SerializedName

data class AdminUser(
    @SerializedName("id") val id: Long,
    @SerializedName("name") val name: String? = null,
    @SerializedName("lastname") val lastname: String? = null,
    @SerializedName("email") val email: String? = null,
    @SerializedName("phone") val phone: String? = null,
    @SerializedName("image") val image: String? = null,
    @SerializedName("active") val active: Boolean = true,
    @SerializedName("roles") val roles: List<String> = emptyList(),
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("last_login_at") val lastLoginAt: String? = null
) {
    val isAdmin: Boolean get() = "ADMIN" in roles
    val fullName: String get() = listOfNotNull(name, lastname).joinToString(" ")
}

data class AuditEntry(
    @SerializedName("id") val id: Long,
    @SerializedName("actor") val actor: String = "",
    @SerializedName("action") val action: String = "",
    @SerializedName("entity") val entity: String = "",
    @SerializedName("entity_id") val entityId: String = "",
    @SerializedName("old_values") val oldValues: String = "",
    @SerializedName("new_values") val newValues: String = "",
    @SerializedName("created_at") val createdAt: String? = null
)

data class ReportSummary(
    @SerializedName("from") val from: String? = null,
    @SerializedName("to") val to: String? = null,
    @SerializedName("revenue") val revenue: Double = 0.0,
    @SerializedName("net_sales") val netSales: Double = 0.0,
    @SerializedName("tax") val tax: Double = 0.0,
    @SerializedName("discounts") val discounts: Double = 0.0,
    @SerializedName("costs") val costs: Double = 0.0,
    @SerializedName("refunds") val refunds: Double = 0.0,
    @SerializedName("profit") val profit: Double = 0.0,
    @SerializedName("orders") val orders: Long = 0,
    @SerializedName("units") val units: Long = 0,
    @SerializedName("average_ticket") val averageTicket: Double = 0.0,
    @SerializedName("missing_cost_lines") val missingCostLines: Long = 0,
    @SerializedName("series") val series: List<ReportPoint> = emptyList(),
    @SerializedName("top_products") val topProducts: List<TopProduct> = emptyList()
)

data class ReportPoint(
    @SerializedName("label") val label: String = "",
    @SerializedName("revenue") val revenue: Double = 0.0,
    @SerializedName("orders") val orders: Long = 0
)

data class TopProduct(
    @SerializedName("id") val id: Long,
    @SerializedName("name") val name: String? = null,
    @SerializedName("units") val units: Long = 0,
    @SerializedName("revenue") val revenue: Double = 0.0
)
