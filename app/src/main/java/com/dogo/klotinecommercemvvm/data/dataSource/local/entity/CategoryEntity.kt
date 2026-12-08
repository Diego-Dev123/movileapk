package com.dogo.klotinecommercemvvm.data.dataSource.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey


@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey var id: String = "",
    @ColumnInfo(name = "name") var name: String = "",
    @ColumnInfo(name = "description") var description: String = "",
    @ColumnInfo(name = "image") var image: String = "",
    @ColumnInfo(name = "offer_percent") var offerPercent: Double? = null,
    @ColumnInfo(name = "offer_start_at") var offerStartAt: String? = null,
    @ColumnInfo(name = "offer_end_at") var offerEndAt: String? = null
)
