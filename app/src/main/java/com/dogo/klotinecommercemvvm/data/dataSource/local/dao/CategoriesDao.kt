package com.dogo.klotinecommercemvvm.data.dataSource.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.dogo.klotinecommercemvvm.data.dataSource.local.entity.CategoryEntity
import kotlinx.coroutines.flow.Flow


//SQLite limita las variables por consulta; los borrados por lista se parten en bloques
private const val SQL_CHUNK = 500

@Dao
interface CategoriesDao {


    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(category: CategoryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(categories: List<CategoryEntity>)

    @Query("SELECT * FROM categories")
    fun getCategories(): Flow<List<CategoryEntity>>


    @Query("UPDATE categories SET name = :name, description = :description, image = :image WHERE id = :id")
    suspend fun update(id: String, name: String, description: String, image: String)


    @Query("DELETE FROM categories WHERE id = :id")
    suspend fun delete(id: String)

    @Query("DELETE FROM categories WHERE id IN (:ids)")
    suspend fun deleteByIds(ids: List<String>)

    //aplica los cambios del servidor en una sola transacción: Room emite una vez, no una por fila
    @Transaction
    suspend fun sync(upserts: List<CategoryEntity>, deletedIds: List<String>) {
        deletedIds.chunked(SQL_CHUNK).forEach { deleteByIds(it) }
        if (upserts.isNotEmpty()) insertAll(upserts)
    }

}
