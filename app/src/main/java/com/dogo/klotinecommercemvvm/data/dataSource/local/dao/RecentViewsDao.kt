package com.dogo.klotinecommercemvvm.data.dataSource.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.dogo.klotinecommercemvvm.data.dataSource.local.entity.RecentViewEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RecentViewsDao {
    // volver a ver un producto solo actualiza la fecha
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(view: RecentViewEntity)

    @Query("SELECT * FROM recent_views ORDER BY viewed_at DESC LIMIT 30")
    fun observe(): Flow<List<RecentViewEntity>>

    // se guardan como máximo 30
    @Query("DELETE FROM recent_views WHERE product_id NOT IN (SELECT product_id FROM recent_views ORDER BY viewed_at DESC LIMIT 30)")
    suspend fun trim()

    @Query("DELETE FROM recent_views")
    suspend fun clear()
}
