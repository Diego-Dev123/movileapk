package com.dogo.klotinecommercemvvm.data.dataSource.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.dogo.klotinecommercemvvm.data.dataSource.local.entity.AddressEntity
import kotlinx.coroutines.flow.Flow

//SQLite limita las variables por consulta; los borrados por lista se parten en bloques
private const val SQL_CHUNK = 500

@Dao
interface AddressDao {

    // REPLACE: crear y editar usan la misma operación (el id viene del backend)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(address: AddressEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(addresses: List<AddressEntity>)

    @Query("SELECT * FROM address WHERE id_user = :idUser ORDER BY CAST(id AS INTEGER)")
    fun getByUser(idUser: String): Flow<List<AddressEntity>>

    @Query("DELETE FROM address WHERE id = :id")
    suspend fun delete(id: String)

    @Query("DELETE FROM address WHERE id IN (:ids)")
    suspend fun deleteByIds(ids: List<String>)

    //aplica los cambios del servidor en una sola transacción: Room emite una vez, no una por fila
    @Transaction
    suspend fun sync(upserts: List<AddressEntity>, deletedIds: List<String>) {
        deletedIds.chunked(SQL_CHUNK).forEach { deleteByIds(it) }
        if (upserts.isNotEmpty()) insertAll(upserts)
    }
}
