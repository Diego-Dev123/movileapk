package com.dogo.klotinecommercemvvm.id

import com.dogo.klotinecommercemvvm.domain.repository.AddressRepository
import com.dogo.klotinecommercemvvm.domain.repository.AuthRepository
import com.dogo.klotinecommercemvvm.domain.repository.CategoriesRepository
import com.dogo.klotinecommercemvvm.domain.repository.ProductRepository
import com.dogo.klotinecommercemvvm.domain.repository.ShoppingBagRepository
import com.dogo.klotinecommercemvvm.domain.repository.UsersRepository
import com.dogo.klotinecommercemvvm.domain.useCase.address.AddressUseCase
import com.dogo.klotinecommercemvvm.domain.useCase.address.CreateAddressUsecase
import com.dogo.klotinecommercemvvm.domain.useCase.address.DeleteAddressUsecase
import com.dogo.klotinecommercemvvm.domain.useCase.address.FindByUserAddressUsecase
import com.dogo.klotinecommercemvvm.domain.useCase.address.UpdateAddressUsecase
import com.dogo.klotinecommercemvvm.domain.repository.LocationRepository
import com.dogo.klotinecommercemvvm.domain.repository.MercadoPagoCheckoutRepository
import com.dogo.klotinecommercemvvm.domain.useCase.location.GetCurrentLocationUseCase
import com.dogo.klotinecommercemvvm.domain.useCase.location.GetDepartmentsUseCase
import com.dogo.klotinecommercemvvm.domain.useCase.location.LocationUseCase
import com.dogo.klotinecommercemvvm.domain.useCase.location.GeocodeAddressUseCase
import com.dogo.klotinecommercemvvm.domain.useCase.location.GeocodeMunicipalityUseCase
import com.dogo.klotinecommercemvvm.domain.useCase.location.ReverseGeocodeUseCase
import com.dogo.klotinecommercemvvm.domain.useCase.location.SearchAddressUseCase
import com.dogo.klotinecommercemvvm.domain.useCase.auth.AuthUseCase
import com.dogo.klotinecommercemvvm.domain.useCase.auth.GetSessionDataUseCase
import com.dogo.klotinecommercemvvm.domain.useCase.auth.LoginUseCase
import com.dogo.klotinecommercemvvm.domain.useCase.auth.RegisterUseCase
import com.dogo.klotinecommercemvvm.domain.useCase.auth.SaveSessionUseCase
import com.dogo.klotinecommercemvvm.domain.useCase.auth.UpdateAddressSessionUseCase
import com.dogo.klotinecommercemvvm.domain.useCase.auth.UpdateSessionUseCase
import com.dogo.klotinecommercemvvm.domain.useCase.auth.logoutUseCase
import com.dogo.klotinecommercemvvm.domain.useCase.categories.CategoriesUseCase
import com.dogo.klotinecommercemvvm.domain.useCase.categories.CreateCategoryUseCase
import com.dogo.klotinecommercemvvm.domain.useCase.categories.DeleteCategoryUseCase
import com.dogo.klotinecommercemvvm.domain.useCase.categories.GetCategoriesUseCase
import com.dogo.klotinecommercemvvm.domain.useCase.categories.GetTrashCategoriesUseCase
import com.dogo.klotinecommercemvvm.domain.useCase.categories.RestoreCategoryUseCase
import com.dogo.klotinecommercemvvm.domain.useCase.products.GetTrashProductsUseCase
import com.dogo.klotinecommercemvvm.domain.useCase.products.RestoreProductUseCase
import com.dogo.klotinecommercemvvm.domain.useCase.categories.UpdateCategoryUseCase
import com.dogo.klotinecommercemvvm.domain.useCase.categories.UpdateCategoryWithImageUseCase
import com.dogo.klotinecommercemvvm.domain.useCase.mercado_pago_checkout_service.CreateCheckoutPreferenceUseCase
import com.dogo.klotinecommercemvvm.domain.useCase.mercado_pago_checkout_service.MercadoPagoCheckoutUseCases
import com.dogo.klotinecommercemvvm.domain.useCase.products.CreateProductUseCase
import com.dogo.klotinecommercemvvm.domain.useCase.products.DeleteProductUseCase
import com.dogo.klotinecommercemvvm.domain.useCase.products.FindAllUseCase
import com.dogo.klotinecommercemvvm.domain.useCase.products.FindByCategoryUseCase
import com.dogo.klotinecommercemvvm.domain.useCase.products.ProductsUseCase
import com.dogo.klotinecommercemvvm.domain.useCase.products.UpdateProductUseCase
import com.dogo.klotinecommercemvvm.domain.useCase.products.UpdateWithImageProductUseCase
import com.dogo.klotinecommercemvvm.domain.useCase.shoppingBag.AddUseCase
import com.dogo.klotinecommercemvvm.domain.useCase.shoppingBag.DeleteUseCase
import com.dogo.klotinecommercemvvm.domain.useCase.shoppingBag.FindAllShoppingBagUseCase
import com.dogo.klotinecommercemvvm.domain.useCase.shoppingBag.FindByIdShoppingBagUseCase
import com.dogo.klotinecommercemvvm.domain.useCase.shoppingBag.ShoppingBagUseCase
import com.dogo.klotinecommercemvvm.domain.useCase.users.GetUserUseCase
import com.dogo.klotinecommercemvvm.domain.useCase.users.UpdateUsersUseCase
import com.dogo.klotinecommercemvvm.domain.useCase.users.UpdateUsersWithImageUseCase
import com.dogo.klotinecommercemvvm.domain.useCase.users.UsersUseCase
import com.dogo.klotinecommercemvvm.domain.repository.OrdersRepository
import com.dogo.klotinecommercemvvm.domain.useCase.mercado_pago_checkout_service.SyncPaymentUseCase
import com.dogo.klotinecommercemvvm.domain.useCase.orders.FindAllOrdersUseCase
import com.dogo.klotinecommercemvvm.domain.useCase.orders.FindOrderByIdUseCase
import com.dogo.klotinecommercemvvm.domain.useCase.orders.FindOrdersByUserUseCase
import com.dogo.klotinecommercemvvm.domain.useCase.orders.OrdersUseCase
import com.dogo.klotinecommercemvvm.domain.useCase.orders.UpdateOrderStatusUseCase
import com.dogo.klotinecommercemvvm.domain.useCase.shoppingBag.ClearShoppingBagUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object UseCaseModule {

    @Provides
    fun provideAuthUseCase(authRepository: AuthRepository) = AuthUseCase(
        login = LoginUseCase(authRepository),
        register = RegisterUseCase(authRepository),
        saveSession = SaveSessionUseCase(authRepository),
        getSessionData = GetSessionDataUseCase(authRepository),
        logout = logoutUseCase(authRepository),
        updateSession = UpdateSessionUseCase(authRepository),
        updateAddressSession = UpdateAddressSessionUseCase(authRepository)
    )

    @Provides
    fun provideUsersUseCase(usersRepository: UsersRepository) = UsersUseCase(
        getUser = GetUserUseCase(usersRepository),
        updateUser = UpdateUsersUseCase(usersRepository),
        updateUserWithImage = UpdateUsersWithImageUseCase(usersRepository)
    )

    @Provides
    fun provideCategoryUseCase(categoriesRepository: CategoriesRepository) = CategoriesUseCase(
        createCategory = CreateCategoryUseCase(categoriesRepository),
        getCategories = GetCategoriesUseCase(categoriesRepository),
        updateCategory = UpdateCategoryUseCase(categoriesRepository),
        updateCategoryWithImage = UpdateCategoryWithImageUseCase(categoriesRepository),
        deleteCategory = DeleteCategoryUseCase(categoriesRepository),
        getTrash = GetTrashCategoriesUseCase(categoriesRepository),
        restoreCategory = RestoreCategoryUseCase(categoriesRepository)
    )

    @Provides
    fun provideProductsUseCase(productRepository: ProductRepository) = ProductsUseCase(
        createProduct = CreateProductUseCase(productRepository),
        FindByCategoryUseCase(productRepository),
        updateProduct = UpdateProductUseCase(productRepository),
        updateWithImageProduct = UpdateWithImageProductUseCase(productRepository),
        deleteProduct = DeleteProductUseCase(productRepository),
        findAll = FindAllUseCase(productRepository),
        getTrash = GetTrashProductsUseCase(productRepository),
        restoreProduct = RestoreProductUseCase(productRepository)
    )

    @Provides
    fun provideShoppingBagsUseCase(shoppingBagRepository: ShoppingBagRepository) = ShoppingBagUseCase(
        add = AddUseCase(shoppingBagRepository),
        delete = DeleteUseCase(shoppingBagRepository),
        findAll = FindAllShoppingBagUseCase(shoppingBagRepository),
        findById = FindByIdShoppingBagUseCase(shoppingBagRepository),
        clear = ClearShoppingBagUseCase(shoppingBagRepository)
    )

    @Provides
    fun provideAddressUseCase(addressRepository: AddressRepository) = AddressUseCase(
        createAddress = CreateAddressUsecase(addressRepository),
        updateAddress = UpdateAddressUsecase(addressRepository),
        findByUserAddress = FindByUserAddressUsecase(addressRepository),
        deleteAddress = DeleteAddressUsecase(addressRepository)
    )

    @Provides
    fun provideLocationUseCase(locationRepository: LocationRepository) = LocationUseCase(
        getDepartments = GetDepartmentsUseCase(locationRepository),
        searchAddress = SearchAddressUseCase(locationRepository),
        geocodeAddress = GeocodeAddressUseCase(locationRepository),
        geocodeMunicipality = GeocodeMunicipalityUseCase(locationRepository),
        reverseGeocode = ReverseGeocodeUseCase(locationRepository),
        getCurrentLocation = GetCurrentLocationUseCase(locationRepository)
    )

    @Provides
    fun provideMercadoPagoCheckoutUseCase(mercadoPagoCheckoutRepository: MercadoPagoCheckoutRepository) =
        MercadoPagoCheckoutUseCases(
            createCheckoutPreference = CreateCheckoutPreferenceUseCase(mercadoPagoCheckoutRepository),
            syncPayment = SyncPaymentUseCase(mercadoPagoCheckoutRepository)
        )

    @Provides
    fun provideOrdersUseCase(ordersRepository: OrdersRepository) = OrdersUseCase(
        findAll = FindAllOrdersUseCase(ordersRepository),
        findByUser = FindOrdersByUserUseCase(ordersRepository),
        findById = FindOrderByIdUseCase(ordersRepository),
        updateStatus = UpdateOrderStatusUseCase(ordersRepository)
    )

    @Provides
    fun provideStoreUseCases(repository: com.dogo.klotinecommercemvvm.domain.repository.StoreRepository) =
        com.dogo.klotinecommercemvvm.domain.useCase.store.StoreUseCases(repository)

    @Provides
    fun provideAdminUseCases(repository: com.dogo.klotinecommercemvvm.domain.repository.AdminRepository) =
        com.dogo.klotinecommercemvvm.domain.useCase.store.AdminUseCases(repository)

    @Provides
    fun provideEngagementUseCases(repository: com.dogo.klotinecommercemvvm.domain.repository.EngagementRepository) =
        com.dogo.klotinecommercemvvm.domain.useCase.engagement.EngagementUseCases(repository)


    @Provides
    fun providePostSaleUseCases(repository: com.dogo.klotinecommercemvvm.domain.repository.PostSaleRepository) =
        com.dogo.klotinecommercemvvm.domain.useCase.postsale.PostSaleUseCases(repository)

    @Provides
    fun providePrivacyUseCases(repository: com.dogo.klotinecommercemvvm.domain.repository.PrivacyRepository) =
        com.dogo.klotinecommercemvvm.domain.useCase.privacy.PrivacyUseCases(repository)
}
