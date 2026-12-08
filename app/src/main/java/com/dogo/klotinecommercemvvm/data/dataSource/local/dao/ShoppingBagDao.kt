package com.dogo.klotinecommercemvvm.data.dataSource.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.dogo.klotinecommercemvvm.data.dataSource.local.entity.ShoppingBagEntity
import kotlinx.coroutines.flow.Flow


@Dao
interface ShoppingBagDao {


    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(product: ShoppingBagEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(product: List<ShoppingBagEntity>)

    @Query("SELECT * FROM shopping_bag")
    fun findAll(): Flow<List<ShoppingBagEntity>>

    @Query("SELECT * FROM shopping_bag  WHERE id = :id")
    suspend fun findById(id: String): ShoppingBagEntity? // null si el producto no está en la bolsa

    @Query("UPDATE shopping_bag SET quantity = :quantity WHERE id = :id")
    suspend fun update(id: String,quantity: Int )


    @Query("DELETE FROM shopping_bag WHERE id = :id")
    suspend fun delete(id: String)

    // tras un pago aprobado
    @Query("DELETE FROM shopping_bag")
    suspend fun deleteAll()


}
