package com.dogo.klotinecommercemvvm.data.dataSource.remote

import com.dogo.klotinecommercemvvm.data.dataSource.remote.service.AddressService
import com.dogo.klotinecommercemvvm.domain.model.Address
import retrofit2.Response

class AddressRemoteDataSourceImpl(private val addressService: AddressService): AddressRemoteDataSource {

    override suspend fun create(address: Address): Response<Address> = addressService.create(address)

    // id e id_user no viajan en el cuerpo: el id va en la ruta y el dueño lo define el token
    override suspend fun update(id: String, address: Address): Response<Address> =
        addressService.update(id, address.copy(id = null, idUser = null))

    override suspend fun delete(id: String): Response<Boolean> = addressService.delete(id)

    override suspend fun findByUser(idUser: String): Response<List<Address>> = addressService.findByUser(idUser)
}
