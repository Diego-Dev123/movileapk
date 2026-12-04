package com.dogo.klotinecommercemvvm.id

import com.dogo.klotinecommercemvvm.data.dataSource.local.dataStore.AuthDataStore
import com.dogo.klotinecommercemvvm.data.dataSource.local.AddressLocalDataSource
import com.dogo.klotinecommercemvvm.data.dataSource.local.AddressLocalDataSourceImpl
import com.dogo.klotinecommercemvvm.data.dataSource.local.dao.AddressDao
import com.dogo.klotinecommercemvvm.data.dataSource.local.AuthLocalDataSource
import com.dogo.klotinecommercemvvm.data.dataSource.local.AuthLocalDataSourceImpl
import com.dogo.klotinecommercemvvm.data.dataSource.local.CategoriesLocalDataSource
import com.dogo.klotinecommercemvvm.data.dataSource.local.CategoriesLocalDataSourceImpl
import com.dogo.klotinecommercemvvm.data.dataSource.local.ProductsLocalDataSource
import com.dogo.klotinecommercemvvm.data.dataSource.local.ProductsLocalDataSourceImpl
import com.dogo.klotinecommercemvvm.data.dataSource.local.ShoppingBagLocalDataSource
import com.dogo.klotinecommercemvvm.data.dataSource.local.ShoppingBagLocalDataSourceImpl
import com.dogo.klotinecommercemvvm.data.dataSource.local.dao.CategoriesDao
import com.dogo.klotinecommercemvvm.data.dataSource.local.dao.ProductsDao
import com.dogo.klotinecommercemvvm.data.dataSource.local.dao.ShoppingBagDao
import android.content.Context
import com.dogo.klotinecommercemvvm.data.dataSource.local.DeviceLocationDataSource
import com.dogo.klotinecommercemvvm.data.dataSource.local.DeviceLocationDataSourceImpl
import com.dogo.klotinecommercemvvm.data.dataSource.local.DivipolaLocalDataSource
import com.dogo.klotinecommercemvvm.data.dataSource.local.DivipolaLocalDataSourceImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object LocalDataModule {

    @Provides
    fun provideAuthLocalDataSource(authDataStore: AuthDataStore): AuthLocalDataSource =
        AuthLocalDataSourceImpl(authDataStore)


    @Provides
    fun providesCategoriesLocalDataSOurce(categoriesDao: CategoriesDao): CategoriesLocalDataSource =
        CategoriesLocalDataSourceImpl(categoriesDao)


    @Provides
    fun providesProductsLocalDataSource(productsDao: ProductsDao): ProductsLocalDataSource =
        ProductsLocalDataSourceImpl(productsDao)

    @Provides
    fun providesShoppingBagLocalDataSource(shoppingBagDao: ShoppingBagDao): ShoppingBagLocalDataSource =
        ShoppingBagLocalDataSourceImpl(shoppingBagDao)

    @Provides
    fun providesAddressLocalDataSource(addressDao: AddressDao): AddressLocalDataSource =
        AddressLocalDataSourceImpl(addressDao)

    //singleton: el JSON de DIVIPOLA se lee una vez y queda en memoria
    @Provides
    @Singleton
    fun providesDivipolaLocalDataSource(@ApplicationContext context: Context): DivipolaLocalDataSource =
        DivipolaLocalDataSourceImpl(context)

    @Provides
    fun providesDeviceLocationDataSource(@ApplicationContext context: Context): DeviceLocationDataSource =
        DeviceLocationDataSourceImpl(context)
}