package com.dogo.klotinecommercemvvm.id

import com.dogo.klotinecommercemvvm.data.dataSource.remote.AuthRemoteDataSource
import com.dogo.klotinecommercemvvm.data.repository.AuthRepositoryImpl
import com.dogo.klotinecommercemvvm.data.repository.UsersRepositoryImpl
import com.dogo.klotinecommercemvvm.data.dataSource.local.AuthLocalDataSource
import com.dogo.klotinecommercemvvm.data.dataSource.local.CategoriesLocalDataSource
import com.dogo.klotinecommercemvvm.data.dataSource.local.ProductsLocalDataSource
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
import com.dogo.klotinecommercemvvm.data.dataSource.remote.service.MercadoPagoCheckoutService
import com.dogo.klotinecommercemvvm.domain.repository.LocationRepository
import com.dogo.klotinecommercemvvm.data.repository.CategoriesRespositoryImpl
import com.dogo.klotinecommercemvvm.data.repository.MercadoPagoCheckoutRepositoryImpl
import com.dogo.klotinecommercemvvm.data.repository.ProductsRepositoryImpl
import com.dogo.klotinecommercemvvm.data.repository.ShoppingBagRepositoryImpl
import com.dogo.klotinecommercemvvm.domain.repository.AddressRepository
import com.dogo.klotinecommercemvvm.domain.repository.AuthRepository
import com.dogo.klotinecommercemvvm.domain.repository.CategoriesRepository
import com.dogo.klotinecommercemvvm.domain.repository.MercadoPagoCheckoutRepository
import com.dogo.klotinecommercemvvm.domain.repository.ProductRepository
import com.dogo.klotinecommercemvvm.domain.repository.ShoppingBagRepository
import com.dogo.klotinecommercemvvm.domain.repository.UsersRepository
import com.dogo.klotinecommercemvvm.data.dataSource.remote.service.OrdersService
import com.dogo.klotinecommercemvvm.data.repository.OrdersRepositoryImpl
import com.dogo.klotinecommercemvvm.domain.repository.OrdersRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    fun provideAuthRepository(
        authRemoteDataSource: AuthRemoteDataSource,
        authLocalDataSource: AuthLocalDataSource,
        shoppingBag: ShoppingBagRepository,
        recentViews: com.dogo.klotinecommercemvvm.data.dataSource.local.dao.RecentViewsDao
    ): AuthRepository = AuthRepositoryImpl(authRemoteDataSource, authLocalDataSource, shoppingBag, recentViews)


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

    // una sola instancia: guarda en memoria la última respuesta del carrito para todas las pantallas
    @Provides
    @Singleton
    fun provideShoppingBagRepository(cartService: com.dogo.klotinecommercemvvm.data.dataSource.remote.service.CartService): ShoppingBagRepository =
        ShoppingBagRepositoryImpl(cartService)



    // una instancia: crear, editar o borrar actualiza la lista abierta en otra pantalla
    @Provides
    @Singleton
    fun provideAddressRepository(
        addressRemoteDataSource: AddressRemoteDataSource,
        authLocalDataSource: AuthLocalDataSource
    ): AddressRepository =
        AddressRepositoryImpl(addressRemoteDataSource, authLocalDataSource)

    // singleton: conserva durante la sesión la caché de sugerencias y de geocodificación inversa
    @Provides
    @Singleton
    fun provideLocationRepository(
        divipolaLocalDataSource: DivipolaLocalDataSource,
        geoRemoteDataSource: GeoRemoteDataSource,
        deviceLocationDataSource: DeviceLocationDataSource
    ): LocationRepository =
        LocationRepositoryImpl(divipolaLocalDataSource, geoRemoteDataSource, deviceLocationDataSource)


    @Provides
    fun provideMercadoPagoCheckoutRepository( mercadoPagoCheckoutService: MercadoPagoCheckoutService): MercadoPagoCheckoutRepository =
        MercadoPagoCheckoutRepositoryImpl(mercadoPagoCheckoutService)

    @Provides
    fun provideOrdersRepository(ordersService: OrdersService): OrdersRepository =
        OrdersRepositoryImpl(ordersService)

    @Provides
    fun provideStoreRepository(service: com.dogo.klotinecommercemvvm.data.dataSource.remote.service.StoreService): com.dogo.klotinecommercemvvm.domain.repository.StoreRepository =
        com.dogo.klotinecommercemvvm.data.repository.StoreRepositoryImpl(service)

    @Provides
    fun provideAdminRepository(service: com.dogo.klotinecommercemvvm.data.dataSource.remote.service.AdminService): com.dogo.klotinecommercemvvm.domain.repository.AdminRepository =
        com.dogo.klotinecommercemvvm.data.repository.AdminRepositoryImpl(service)

    @Provides
    fun provideEngagementRepository(
        service: com.dogo.klotinecommercemvvm.data.dataSource.remote.service.EngagementService,
        dao: com.dogo.klotinecommercemvvm.data.dataSource.local.dao.RecentViewsDao
    ): com.dogo.klotinecommercemvvm.domain.repository.EngagementRepository =
        com.dogo.klotinecommercemvvm.data.repository.EngagementRepositoryImpl(service, dao)



    @Provides
    fun providePostSaleRepository(service: com.dogo.klotinecommercemvvm.data.dataSource.remote.service.PostSaleService): com.dogo.klotinecommercemvvm.domain.repository.PostSaleRepository =
        com.dogo.klotinecommercemvvm.data.repository.PostSaleRepositoryImpl(service)

    @Provides
    fun providePrivacyRepository(service: com.dogo.klotinecommercemvvm.data.dataSource.remote.service.PrivacyService): com.dogo.klotinecommercemvvm.domain.repository.PrivacyRepository =
        com.dogo.klotinecommercemvvm.data.repository.PrivacyRepositoryImpl(service)
}
