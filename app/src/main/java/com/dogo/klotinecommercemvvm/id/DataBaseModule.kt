package com.dogo.klotinecommercemvvm.id

import android.app.Application
import androidx.room.Room
import com.dogo.klotinecommercemvvm.data.dataSource.local.dao.AddressDao
import com.dogo.klotinecommercemvvm.data.dataSource.local.dao.CategoriesDao
import com.dogo.klotinecommercemvvm.data.dataSource.local.dao.ProductsDao
import com.dogo.klotinecommercemvvm.data.dataSource.local.dao.ShoppingBagDao
import com.dogo.klotinecommercemvvm.data.dataSource.local.db.EcommerceDB
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
object DataBaseModule {


    @Provides
    @Singleton
    fun provideDataBase(app: Application): EcommerceDB =
        Room.databaseBuilder(app, EcommerceDB::class.java, "ecommerce_db")
            .addMigrations(EcommerceDB.MIGRATION_3_4, EcommerceDB.MIGRATION_4_5, EcommerceDB.MIGRATION_5_6, EcommerceDB.MIGRATION_6_7, EcommerceDB.MIGRATION_7_8, EcommerceDB.MIGRATION_8_9)
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    @Singleton
    fun provideCategoryDao(db: EcommerceDB): CategoriesDao = db.categoryDao()


    @Provides
    @Singleton
    fun provideProdcutsDao(db: EcommerceDB): ProductsDao = db.productDao()

    @Provides
    @Singleton
    fun provideShoppingBagDao(db: EcommerceDB): ShoppingBagDao = db.shoppingBagDao()

    @Provides
    @Singleton
    fun provideAddressDao(db: EcommerceDB): AddressDao = db.addressDao()

    @Provides
    @Singleton
    fun provideRecentViewsDao(db: EcommerceDB) = db.recentViewsDao()
}
