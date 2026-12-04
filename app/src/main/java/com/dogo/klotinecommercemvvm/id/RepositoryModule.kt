package com.dogo.klotinecommercemvvm.id

import com.dogo.klotinecommercemvvm.data.dataSource.remote.AuthRemoteDataSource
import com.dogo.klotinecommercemvvm.data.repository.AuthRepositoryImpl
import com.dogo.klotinecommercemvvm.data.repository.UsersRepositoryImpl
import com.dogo.klotinecommercemvvm.data.dataSource.local.AuthLocalDataSource
import com.dogo.klotinecommercemvvm.data.dataSource.local.CategoriesLocalDataSource
import com.dogo.klotinecommercemvvm.data.dataSource.local.ProductsLocalDataSource
import com.dogo.klotinecommercemvvm.data.dataSource.local.ShoppingBagLocalDataSource
import com.dogo.klotinecommercemvvm.data.dataSource.remote.AddressRemoteDataSource
import com.dogo.klotinecommercemvvm.data.dataSource.remote.CategoryRemoteDataSource
import com.dogo.klotinecommercemvvm.data.dataSource.remote.ProductsRemoteDataSource
import com.dogo.klotinecommercemvvm.data.dataSource.remote.UsersRemoteDataSource
import com.dogo.klotinecommercemvvm.data.repository.AddressRepositoryImpl
import com.dogo.klotinecommercemvvm.data.repository.LocationRepositoryImpl
import com.dogo.klotinecommercemvvm.data.dataSource.local.DeviceLocationDataSource
import com.dogo.klotinecommercemvvm.data.dataSource.local.DivipolaLocalDataSource
import com.dogo.klotinecommercemvvm.data.dataSource.remote.GeoRemoteDataSource
import com.dogo.klotinecommercemvvm.data.dataSource.local.AddressLocalDataSource
import com.dogo.klotinecommercemvvm.domain.repository.LocationRepository
import com.dogo.klotinecommercemvvm.data.repository.CategoriesRespositoryImpl
import com.dogo.klotinecommercemvvm.data.repository.ProductsRepositoryImpl
import com.dogo.klotinecommercemvvm.data.repository.ShoppingBagRepositoryImpl
import com.dogo.klotinecommercemvvm.domain.repository.AddressRepository
import com.dogo.klotinecommercemvvm.domain.repository.AuthRepository
import com.dogo.klotinecommercemvvm.domain.repository.CategoriesRepository
import com.dogo.klotinecommercemvvm.domain.repository.ProductRepository
import com.dogo.klotinecommercemvvm.domain.repository.ShoppingBagRepository
import com.dogo.klotinecommercemvvm.domain.repository.UsersRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    fun provideAuthRepository(authRemoteDataSource: AuthRemoteDataSource, authLocalDataSource: AuthLocalDataSource): AuthRepository =
        AuthRepositoryImpl(authRemoteDataSource, authLocalDataSource)


    @Provides
    fun provideUsersRepository(usersRemoteDataSource: UsersRemoteDataSource): UsersRepository =
        UsersRepositoryImpl(usersRemoteDataSource)

    @Provides
    fun provideCategoryRepository(
        categoryRemoteDataSource: CategoryRemoteDataSource,
        categoriesLocalDataSource: CategoriesLocalDataSource,
        productsLocalDataSource: ProductsLocalDataSource
    ): CategoriesRepository=
        CategoriesRespositoryImpl(categoryRemoteDataSource, categoriesLocalDataSource, productsLocalDataSource)

    @Provides
    fun provideProductRepository(productsRemoteDataSource: ProductsRemoteDataSource, producstLocalDataSource: ProductsLocalDataSource): ProductRepository=
        ProductsRepositoryImpl(productsRemoteDataSource, producstLocalDataSource)

    @Provides
    fun provideShoppingBagRepository( shoppingBagtLocalDataSource: ShoppingBagLocalDataSource): ShoppingBagRepository =
        ShoppingBagRepositoryImpl(shoppingBagtLocalDataSource)



    @Provides
    fun provideAddressRepository(
        addressRemoteDataSource: AddressRemoteDataSource,
        addressLocalDataSource: AddressLocalDataSource,
        authLocalDataSource: AuthLocalDataSource
    ): AddressRepository =
        AddressRepositoryImpl(addressRemoteDataSource, addressLocalDataSource, authLocalDataSource)

    // singleton: conserva durante la sesión la caché de sugerencias y de geocodificación inversa
    @Provides
    @Singleton
    fun provideLocationRepository(
        divipolaLocalDataSource: DivipolaLocalDataSource,
        geoRemoteDataSource: GeoRemoteDataSource,
        deviceLocationDataSource: DeviceLocationDataSource
    ): LocationRepository =
        LocationRepositoryImpl(divipolaLocalDataSource, geoRemoteDataSource, deviceLocationDataSource)
}