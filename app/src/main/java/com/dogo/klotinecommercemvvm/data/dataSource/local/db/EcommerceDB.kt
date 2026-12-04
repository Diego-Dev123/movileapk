package com.dogo.klotinecommercemvvm.data.dataSource.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.dogo.klotinecommercemvvm.data.dataSource.local.dao.AddressDao
import com.dogo.klotinecommercemvvm.data.dataSource.local.dao.CategoriesDao
import com.dogo.klotinecommercemvvm.data.dataSource.local.dao.ProductsDao
import com.dogo.klotinecommercemvvm.data.dataSource.local.dao.ShoppingBagDao
import com.dogo.klotinecommercemvvm.data.dataSource.local.entity.AddressEntity
import com.dogo.klotinecommercemvvm.data.dataSource.local.entity.CategoryEntity
import com.dogo.klotinecommercemvvm.data.dataSource.local.entity.ProductEntity
import com.dogo.klotinecommercemvvm.data.dataSource.local.entity.ShoppingBagEntity

@Database(
    entities = [CategoryEntity::class, ProductEntity::class, ShoppingBagEntity::class, AddressEntity::class],
    version = 4,
    exportSchema = false
)
abstract class EcommerceDB: RoomDatabase(){
    abstract fun categoryDao(): CategoriesDao //data acces object
    abstract fun productDao(): ProductsDao

    abstract fun shoppingBagDao(): ShoppingBagDao

    abstract fun addressDao(): AddressDao

    companion object {
        // 3 -> 4: solo se agrega la tabla de direcciones. Sin esta migración Room borraría toda la base
        // (fallbackToDestructiveMigration) y el carrito, que solo vive en el dispositivo, se perdería.
        // El SQL debe coincidir exactamente con AddressEntity o Room rechaza la base al abrirla.
        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `address` (" +
                        "`id` TEXT NOT NULL, " +
                        "`address` TEXT NOT NULL, " +
                        "`neighborhood` TEXT, " +
                        "`id_user` TEXT NOT NULL, " +
                        "`department_code` TEXT, " +
                        "`department` TEXT, " +
                        "`municipality_code` TEXT, " +
                        "`municipality` TEXT, " +
                        "`latitude` REAL, " +
                        "`longitude` REAL, " +
                        "PRIMARY KEY(`id`))"
                )
            }
        }
    }
}
