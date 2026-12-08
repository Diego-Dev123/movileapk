package com.dogo.klotinecommercemvvm.data.dataSource.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

// productos vistos en este celular (un registro por producto: sin duplicados)
@Entity(tableName = "recent_views")
data class RecentViewEntity(
    @PrimaryKey @ColumnInfo("product_id") val productId: String,
    @ColumnInfo("product_json") val productJson: String,
    @ColumnInfo("viewed_at") val viewedAt: Long
)
