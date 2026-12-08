package com.dogo.klotinecommercemvvm.data.repository

import com.dogo.klotinecommercemvvm.data.dataSource.local.AuthLocalDataSource
import com.dogo.klotinecommercemvvm.data.dataSource.remote.AuthRemoteDataSource
import com.dogo.klotinecommercemvvm.domain.model.Address
import com.dogo.klotinecommercemvvm.domain.model.AuthResponse
import com.dogo.klotinecommercemvvm.domain.model.User
import com.dogo.klotinecommercemvvm.domain.repository.AuthRepository
import com.dogo.klotinecommercemvvm.domain.util.Resource
import com.dogo.klotinecommercemvvm.domain.util.ResponseToRequest
import kotlinx.coroutines.flow.Flow


class AuthRepositoryImpl(
    private val authRemoteDataSource: AuthRemoteDataSource,
    private val authLocalDataSource: AuthLocalDataSource,
    private val shoppingBag: com.dogo.klotinecommercemvvm.domain.repository.ShoppingBagRepository,
    // "vistos recientemente" se guarda en el teléfono: se borra al cerrar sesión para no mezclar cuentas
    private val recentViews: com.dogo.klotinecommercemvvm.data.dataSource.local.dao.RecentViewsDao
    ): AuthRepository {
    override suspend fun login(email: String, password: String): Resource<AuthResponse> =
        ResponseToRequest.send { authRemoteDataSource.login(email,password) }

    override suspend fun register(user: User): Resource<AuthResponse> = ResponseToRequest.send { authRemoteDataSource.register(user) }

    override suspend fun saveSession(authResponse: AuthResponse) {
        // el carrito vive en el backend por cuenta: se olvida el de la sesión anterior y se pide el nuevo
        shoppingBag.reset()
        authLocalDataSource.saveSession(authResponse)
    }

    override suspend fun updateSession(user: User) = authLocalDataSource.updateSession(user)

    override suspend fun updateAddressSession(address: Address?) = authLocalDataSource.updateAddress(address)

    override suspend fun logout() {
        shoppingBag.reset()
        runCatching { recentViews.clear() }
        authLocalDataSource.logout()
    }

    override fun getSessionData(): Flow<AuthResponse> = authLocalDataSource.getSessionData()


}