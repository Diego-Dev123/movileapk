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
    entities = [CategoryEntity::class, ProductEntity::class, ShoppingBagEntity::class, AddressEntity::class,
        com.dogo.klotinecommercemvvm.data.dataSource.local.entity.RecentViewEntity::class],
    version = 9,
    exportSchema = false
)
abstract class EcommerceDB: RoomDatabase(){
    abstract fun categoryDao(): CategoriesDao //data acces object
    abstract fun productDao(): ProductsDao

    abstract fun shoppingBagDao(): ShoppingBagDao

    abstract fun addressDao(): AddressDao

    abstract fun recentViewsDao(): com.dogo.klotinecommercemvvm.data.dataSource.local.dao.RecentViewsDao

    companion object {
        // 8 -> 9: oferta automática vigente del producto (para el precio tachado sin conexión)
        val MIGRATION_8_9 = object : Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `products` ADD COLUMN `active_offer_percent` REAL")
                db.execSQL("ALTER TABLE `products` ADD COLUMN `active_offer_ends_at` TEXT")
                db.execSQL("ALTER TABLE `categories` ADD COLUMN `offer_percent` REAL")
                db.execSQL("ALTER TABLE `categories` ADD COLUMN `offer_start_at` TEXT")
                db.execSQL("ALTER TABLE `categories` ADD COLUMN `offer_end_at` TEXT")
            }
        }

        // 7 -> 8: precio con IVA calculado por el backend (el precio guardado es sin IVA)
        val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `products` ADD COLUMN `price_with_tax` REAL")
                db.execSQL("ALTER TABLE `products` ADD COLUMN `applied_tax_rate` REAL")
                // carrito y direcciones ahora viven en el backend: se borran las copias viejas del teléfono
                db.execSQL("DELETE FROM `shopping_bag`")
                db.execSQL("DELETE FROM `address`")
            }
        }

        // 6 -> 7: lanzamientos y preventa del producto (columnas nuevas)
        val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                listOf("`phase` TEXT", "`effective_price` REAL", "`launch_at` TEXT", "`presale_start_at` TEXT",
                    "`presale_end_at` TEXT", "`presale_left` INTEGER").forEach {
                    db.execSQL("ALTER TABLE `products` ADD COLUMN $it")
                }
            }
        }

        // 5 -> 6: historial de productos vistos (tabla nueva)
        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `recent_views` (`product_id` TEXT NOT NULL, `product_json` TEXT NOT NULL, " +
                        "`viewed_at` INTEGER NOT NULL, PRIMARY KEY(`product_id`))"
                )
            }
        }

        // 4 -> 5: stock visible del producto (columnas nuevas, nada se borra)
        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `products` ADD COLUMN `available` INTEGER")
                db.execSQL("ALTER TABLE `products` ADD COLUMN `stock_status` TEXT")
            }
        }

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
