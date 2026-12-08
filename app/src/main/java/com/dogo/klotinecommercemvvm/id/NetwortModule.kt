package com.dogo.klotinecommercemvvm.id

import android.util.Log
import com.dogo.klotinecommercemvvm.core.Config.BASE_URL
import com.dogo.klotinecommercemvvm.data.dataSource.local.dataStore.AuthDataStore
import com.dogo.klotinecommercemvvm.data.dataSource.remote.service.AddressService
import com.dogo.klotinecommercemvvm.data.dataSource.remote.service.AuthService
import com.dogo.klotinecommercemvvm.data.dataSource.remote.service.CategoriesService
import com.dogo.klotinecommercemvvm.data.dataSource.remote.service.GeoService
import com.dogo.klotinecommercemvvm.data.dataSource.remote.service.MercadoPagoCheckoutService
import com.dogo.klotinecommercemvvm.data.dataSource.remote.service.OrdersService
import com.dogo.klotinecommercemvvm.data.dataSource.remote.service.ProductService
import com.dogo.klotinecommercemvvm.data.dataSource.remote.service.UsersService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Qualifier
import javax.inject.Singleton
@Retention
@Qualifier
annotation class Defaultretrofit


@Module
@InstallIn(SingletonComponent::class)
object NetworModule {

    // aparece en "Sesiones activas" del centro de privacidad
    private val DEVICE_NAME: String = "${android.os.Build.MANUFACTURER.replaceFirstChar { it.uppercase() }} ${android.os.Build.MODEL}"
        .replace(Regex("[^ -~]"), "").take(120)

    @Provides
    @Singleton
    fun provideOkHttpClient(dataStore: AuthDataStore) = OkHttpClient.Builder()
        // el servidor en la nube puede tardar en "despertar" o en responder con datos móviles lentos:
        // con los 10 s por defecto se cortaba y mostraba "el servidor tardó demasiado"
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS) // subida de fotos de productos
        .addInterceptor {
        // si la petición ya trae su Authorization (p. ej. al cerrar sesión) no se toca
        if (it.request().header("Authorization") != null) return@addInterceptor it.proceed(it.request())
        val token = runBlocking {
            dataStore.getData().first().token
        }
        val newRequest = it.request().newBuilder().addHeader("Authorization", token ?: "")
            .header("X-Device-Name", DEVICE_NAME).build()
        val response = it.proceed(newRequest)
        // con sesión iniciada, un 401 significa que el backend invalidó el token
        if (response.code == 401 && !token.isNullOrBlank() && !newRequest.url.encodedPath.contains("/auth/")) {
            com.dogo.klotinecommercemvvm.core.SessionEvents.expire()
        }
        response
    }.build()


    @Provides
    @Singleton
    @Defaultretrofit
    fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit{
        return Retrofit
            .Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @Provides
    @Singleton
    fun provideCartService(@Defaultretrofit retrofit: Retrofit): com.dogo.klotinecommercemvvm.data.dataSource.remote.service.CartService =
        retrofit.create(com.dogo.klotinecommercemvvm.data.dataSource.remote.service.CartService::class.java)

    @Provides
    @Singleton
    fun providePostSaleService(@Defaultretrofit retrofit: Retrofit): com.dogo.klotinecommercemvvm.data.dataSource.remote.service.PostSaleService =
        retrofit.create(com.dogo.klotinecommercemvvm.data.dataSource.remote.service.PostSaleService::class.java)

    @Provides
    @Singleton
    fun providePrivacyService(@Defaultretrofit retrofit: Retrofit): com.dogo.klotinecommercemvvm.data.dataSource.remote.service.PrivacyService =
        retrofit.create(com.dogo.klotinecommercemvvm.data.dataSource.remote.service.PrivacyService::class.java)

    @Provides
    @Singleton
    fun providAuthService(@Defaultretrofit retrofit: Retrofit): AuthService{
        return retrofit.create(AuthService::class.java)
    }

    @Provides
    @Singleton
    fun providUsersService(@Defaultretrofit retrofit: Retrofit): UsersService {
        return retrofit.create(UsersService::class.java)
    }

    @Provides
    @Singleton
    fun provideCategoryService(@Defaultretrofit retrofit: Retrofit): CategoriesService {
        return retrofit.create(CategoriesService::class.java)
    }


    @Provides
    @Singleton
    fun provideProductService(@Defaultretrofit retrofit: Retrofit): ProductService {
        return retrofit.create(ProductService::class.java)
    }
    @Provides
    @Singleton
    fun provideAddressService(@Defaultretrofit retrofit: Retrofit): AddressService {
        return retrofit.create(AddressService::class.java)
    }

    @Provides
    @Singleton
    fun provideGeoService(@Defaultretrofit retrofit: Retrofit): GeoService {
        return retrofit.create(GeoService::class.java)
    }

    @Provides
    @Singleton
    fun provideMercadoPagoCheckoutService(@Defaultretrofit retrofit: Retrofit): MercadoPagoCheckoutService {
        return retrofit.create(MercadoPagoCheckoutService::class.java)
    }

    @Provides
    @Singleton
    fun provideOrdersService(@Defaultretrofit retrofit: Retrofit): OrdersService {
        return retrofit.create(OrdersService::class.java)
    }

    @Provides
    @Singleton
    fun provideStoreService(@Defaultretrofit retrofit: Retrofit): com.dogo.klotinecommercemvvm.data.dataSource.remote.service.StoreService =
        retrofit.create(com.dogo.klotinecommercemvvm.data.dataSource.remote.service.StoreService::class.java)

    @Provides
    @Singleton
    fun provideAdminService(@Defaultretrofit retrofit: Retrofit): com.dogo.klotinecommercemvvm.data.dataSource.remote.service.AdminService =
        retrofit.create(com.dogo.klotinecommercemvvm.data.dataSource.remote.service.AdminService::class.java)

    @Provides
    @Singleton
    fun provideEngagementService(@Defaultretrofit retrofit: Retrofit): com.dogo.klotinecommercemvvm.data.dataSource.remote.service.EngagementService =
        retrofit.create(com.dogo.klotinecommercemvvm.data.dataSource.remote.service.EngagementService::class.java)
}
