package com.dogo.klotinecommercemvvm.data.repository

import com.dogo.klotinecommercemvvm.core.ImageUrl
import com.dogo.klotinecommercemvvm.data.dataSource.local.ProductsLocalDataSource
import com.dogo.klotinecommercemvvm.data.dataSource.local.entity.ProductEntity
import retrofit2.Response
import com.dogo.klotinecommercemvvm.data.dataSource.remote.ProductsRemoteDataSource
import com.dogo.klotinecommercemvvm.data.mapper.toProduct
import com.dogo.klotinecommercemvvm.data.mapper.toProductEntity
import com.dogo.klotinecommercemvvm.domain.model.Product
import com.dogo.klotinecommercemvvm.domain.model.TrashedProduct
import com.dogo.klotinecommercemvvm.domain.util.asTrashResult
import com.dogo.klotinecommercemvvm.domain.repository.ProductRepository
import com.dogo.klotinecommercemvvm.domain.util.Resource
import com.dogo.klotinecommercemvvm.domain.util.ResponseToRequest
import kotlinx.coroutines.flow.Flow
import java.io.File

class ProductsRepositoryImpl(
    private val remoteDataSource: ProductsRemoteDataSource,
    private val localDataSource: ProductsLocalDataSource
    ): ProductRepository {


    //Room primero (respuesta inmediata) y una sola consulta al servidor que actualiza Room
    override fun findAll(): Flow<Resource<List<Product>>> = cacheFirstFlow(
        observeLocal = { localDataSource.findAll() },
        refreshFromRemote = { cached -> refreshFromRemote(cached) { remoteDataSource.findAll() } },
        toDomain = ProductEntity::toProduct
    )

    override fun findByCategory(idCategory: String, emitCachedFirst: Boolean): Flow<Resource<List<Product>>> = cacheFirstFlow(
        observeLocal = { localDataSource.findByCategory(idCategory) },
        refreshFromRemote = { cached -> refreshFromRemote(cached) { remoteDataSource.findByCategory(idCategory) } },
        toDomain = ProductEntity::toProduct,
        emitCachedFirst = emitCachedFirst
    )

    //el servidor manda: lo que ya no existe en el backend se quita de Room y lo distinto se actualiza
    private suspend fun refreshFromRemote(
        cached: List<ProductEntity>,
        fetch: suspend () -> Response<List<Product>>
    ): Resource.Failure? {
        val result = remoteCall { ResponseToRequest.send(fetch()) }
        return when (result) {
            is Resource.Success -> {
                val remote = result.data.map { it.toProductEntity() }
                val remoteIds = remote.map { it.id }.toSet()
                val cachedById = cached.associateBy { it.id }
                val deletedIds = cachedById.keys.filter { it !in remoteIds }
                val upserts = remote.filter { cachedById[it.id] != it }
                if (deletedIds.isNotEmpty() || upserts.isNotEmpty()) {
                    localDataSource.sync(upserts, deletedIds)
                }
                null
            }
            is Resource.Failure -> result
            else -> Resource.Failure("No se pudo conectar con el servidor")
        }
    }


    override suspend fun create(
        product: Product,
        files: List<File>
    ): Resource<Product> {
        ResponseToRequest.send { remoteDataSource.create(product, files) }.run {
            return when(this){
                is  Resource.Success -> {
                    localDataSource.insert(this.data.toProductEntity())
                    Resource.Success(this.data)
                }
                is Resource.Failure -> this //conserva el motivo real (red caída, 401, etc.)
                else -> (Resource.Failure("error desconocido al crear la categoria"))
            }
        }
    }

    override suspend fun update(
        id: String,
        product: Product,
    ): Resource<Product> {
        ResponseToRequest.send { remoteDataSource.update(id, product) }.run {
            return when(this){
                is  Resource.Success -> {
                    localDataSource.update(
                        id = this.data.id ?: "",
                        name = this.data.name,
                        description = this.data.description,
                        image1 = ImageUrl.normalize(this.data.image1) ?: "",
                        image2 = ImageUrl.normalize(this.data.image2) ?: "",
                        price = this.data.price
                    )
                    Resource.Success(this.data)
                }
                is Resource.Failure -> this //conserva el motivo real (red caída, 401, etc.)
                else -> (Resource.Failure("error desconocido al editar"))
            }
        }
    }

    override suspend fun updateWithImage(
        id: String,
        product: Product,
        files: List<File>?
    ): Resource<Product> {
        ResponseToRequest.send { remoteDataSource.updateWithImage(id, product, files) }.run {
            return when(this){
                is  Resource.Success -> {
                    localDataSource.update(
                        id = this.data.id ?: "",
                        name = this.data.name,
                        description = this.data.description,
                        image1 = ImageUrl.normalize(this.data.image1) ?: "",
                        image2 = ImageUrl.normalize(this.data.image2) ?: "",
                        price = this.data.price
                    )
                    Resource.Success(this.data)
                }
                is Resource.Failure -> this //conserva el motivo real (red caída, 401, etc.)
                else -> (Resource.Failure("error desconocido al editar"))
            }
        }
    }

    override suspend fun delete(id: String): Resource<Unit> {
        val result: Resource<Unit> =
            ResponseToRequest.send { remoteDataSource.delete(id) }

        return when (result) {
            is Resource.Success<*> -> {
                localDataSource.delete(id)
                Resource.Success(Unit)
            }

            is Resource.Failure -> result.asTrashResult()

            else -> Resource.Failure("Error desconocido al eliminar")
        }
    }

    override suspend fun getTrash(): Resource<List<TrashedProduct>> =
        try {
            ResponseToRequest.send { remoteDataSource.getTrash() }.asTrashResult()
        } catch (e: Exception) {
            Resource.Failure(e.message ?: "Error al consultar la papelera")
        }

    override suspend fun restore(id: String): Resource<Product> {
        val result = try {
            ResponseToRequest.send { remoteDataSource.restore(id) }.asTrashResult(
                conflictMessage = "No se puede restaurar el producto porque su categoría está eliminada. Restaura primero la categoría."
            )
        } catch (e: Exception) {
            Resource.Failure(e.message ?: "Error al restaurar el producto")
        }

        if (result is Resource.Success) {
            //el producto vuelve a la caché local; los listados activos se actualizan por el Flow de Room
            localDataSource.insert(result.data.toProductEntity())
        }
        return result
    }

}