package com.dogo.klotinecommercemvvm.data.dataSource.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.dogo.klotinecommercemvvm.data.dataSource.local.entity.ProductEntity
import com.dogo.klotinecommercemvvm.domain.model.Product
import kotlinx.coroutines.flow.Flow


//SQLite limita las variables por consulta; los borrados por lista se parten en bloques
private const val SQL_CHUNK = 500

@Dao
interface ProductsDao {


    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(product: ProductEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(product: List<ProductEntity>)

    @Query("SELECT * FROM products")
    fun findAll(): Flow<List<ProductEntity>>
//CAMELPIECASE
    @Query("SELECT * FROM products WHERE id_category = :idCategory")
    fun findByCategory(idCategory: String): Flow<List<ProductEntity>>



    @Query("UPDATE products SET name = :name, " + "description = :description, image1 = :image1, image2 = :image2, price= :price WHERE id = :id")
    suspend fun update(id: String, name: String, description: String, image1: String, image2: String, price: Double)


    @Query("DELETE FROM products WHERE id = :id")
    suspend fun delete(id: String)

    @Query("DELETE FROM products WHERE id IN (:ids)")
    suspend fun deleteByIds(ids: List<String>)

    //aplica los cambios del servidor en una sola transacción: Room emite una vez, no una por fila
    @Transaction
    suspend fun sync(upserts: List<ProductEntity>, deletedIds: List<String>) {
        deletedIds.chunked(SQL_CHUNK).forEach { deleteByIds(it) }
        if (upserts.isNotEmpty()) insertAll(upserts)
    }

    //al eliminar una categoría sus productos quedan ocultos también en la caché local
    @Query("DELETE FROM products WHERE id_category = :idCategory")
    suspend fun deleteByCategory(idCategory: String)

}
