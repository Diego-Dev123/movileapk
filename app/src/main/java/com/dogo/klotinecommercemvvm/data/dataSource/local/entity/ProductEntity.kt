package com.dogo.klotinecommercemvvm.data.dataSource.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import java.io.Serializable
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val id: String = "",
    @ColumnInfo("name")val name: String = "",
    @ColumnInfo("description") val description: String = "",
    @ColumnInfo("price")val price: Double = 0.0,
    @ColumnInfo("image1")val image1: String = "",
    @ColumnInfo("image2")val image2: String = "",
    @ColumnInfo("id_category")val idCategory:String = "",
    @ColumnInfo("available") val available: Int? = null,
    @ColumnInfo("stock_status") val stockStatus: String? = null,
    @ColumnInfo("phase") val phase: String? = null,
    @ColumnInfo("effective_price") val effectivePrice: Double? = null,
    @ColumnInfo("launch_at") val launchAt: String? = null,
    @ColumnInfo("presale_start_at") val presaleStartAt: String? = null,
    @ColumnInfo("presale_end_at") val presaleEndAt: String? = null,
    @ColumnInfo("presale_left") val presaleLeft: Int? = null,
    @ColumnInfo("price_with_tax") val priceWithTax: Double? = null,
    @ColumnInfo("applied_tax_rate") val appliedTaxRate: Double? = null,
    @ColumnInfo("active_offer_percent") val activeOfferPercent: Double? = null,
    @ColumnInfo("active_offer_ends_at") val activeOfferEndsAt: String? = null,


)