package com.dogo.klotinecommercemvvm.data.repository

import com.dogo.klotinecommercemvvm.core.ImageUrl
import com.dogo.klotinecommercemvvm.data.dataSource.local.CategoriesLocalDataSource
import com.dogo.klotinecommercemvvm.data.dataSource.local.ProductsLocalDataSource
import com.dogo.klotinecommercemvvm.data.dataSource.local.entity.CategoryEntity
import com.dogo.klotinecommercemvvm.data.dataSource.remote.CategoryRemoteDataSource
import com.dogo.klotinecommercemvvm.data.mapper.toCategory
import com.dogo.klotinecommercemvvm.data.mapper.toCategoryEntity
import com.dogo.klotinecommercemvvm.domain.model.Category
import com.dogo.klotinecommercemvvm.domain.model.TrashedCategory
import com.dogo.klotinecommercemvvm.domain.util.asTrashResult
import com.dogo.klotinecommercemvvm.domain.repository.CategoriesRepository
import com.dogo.klotinecommercemvvm.domain.util.Resource
import com.dogo.klotinecommercemvvm.domain.util.ResponseToRequest
import kotlinx.coroutines.flow.Flow
import java.io.File

class CategoriesRespositoryImpl(
    private val remoteDataSource: CategoryRemoteDataSource,
    private val localDataSource: CategoriesLocalDataSource,
    private val productsLocalDataSource: ProductsLocalDataSource
):
    CategoriesRepository {


    override suspend fun create(category: Category, file: File): Resource<Category>{
        ResponseToRequest.send { remoteDataSource.create(category, file) }.run {
            return when(this){
                is Resource.Success ->{
                    localDataSource.create(this.data.toCategoryEntity())
                    Resource.Success(this.data)
                }
                is Resource.Failure -> this //conserva el motivo real (red caída, 401, etc.)
                else-> {
                    Resource.Failure("Error Desconocido")
                }
            }
        }
    }


    //Room primero (respuesta inmediata) y una sola consulta al servidor que actualiza Room
    override fun getCategpries(): Flow<Resource<List<Category>>> = cacheFirstFlow(
        observeLocal = { localDataSource.getCategories() },
        refreshFromRemote = ::refreshFromRemote,
        toDomain = CategoryEntity::toCategory
    )

    //el servidor manda: lo que ya no existe en el backend se quita de Room y lo distinto se actualiza
    private suspend fun refreshFromRemote(cached: List<CategoryEntity>): Resource.Failure? {
        val result = remoteCall { ResponseToRequest.send { remoteDataSource.getCategories() } }
        return when (result) {
            is Resource.Success -> {
                val remote = result.data.map { it.toCategoryEntity() }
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

    override suspend fun update(
        id: String,
        category: Category
    ): Resource<Category> {
        ResponseToRequest.send { remoteDataSource.update(id, category) }.run {
            return when(this){
                is Resource.Success ->{
                    localDataSource.update(
                        id = this.data.id ?: "",
                        name = this.data.name,
                        description = this.data.description,
                        image = ImageUrl.normalize(this.data.image) ?: ""
                    )
                    Resource.Success(this.data)
                }
                is Resource.Failure -> this //conserva el motivo real (red caída, 401, etc.)
                else-> {
                    Resource.Failure("Error Desconocido")
                }
            }
        }
    }

    override suspend fun updateWithImage(
        id: String,
        category: Category,
        file: File
    ): Resource<Category> {
        ResponseToRequest.send { remoteDataSource.updatewithImage(id, category,file) }.run {
            return when(this){
                is Resource.Success ->{
                    localDataSource.update(
                        id = this.data.id ?: "",
                        name = this.data.name,
                        description = this.data.description,
                        image = ImageUrl.normalize(this.data.image) ?: ""
                    )
                    Resource.Success(this.data)
                }
                is Resource.Failure -> this //conserva el motivo real (red caída, 401, etc.)
                else-> {
                    Resource.Failure("Error Desconocido")
                }
            }
        }

    }

    override suspend fun delete(id: String): Resource<Unit> {
        val result = ResponseToRequest.send { remoteDataSource.delete(id) }.asTrashResult()
        return when(result){
            is Resource.Success ->{
                //solo después de la confirmación del backend se ocultan categoría y productos en local
                localDataSource.delete(id)
                productsLocalDataSource.deleteByCategory(id)
                Resource.Success(Unit)
            }
            is Resource.Failure -> result
            else-> {
                Resource.Failure("Error Desconocido")
            }
        }
    }

    override suspend fun getTrash(): Resource<List<TrashedCategory>> =
        try {
            ResponseToRequest.send { remoteDataSource.getTrash() }.asTrashResult()
        } catch (e: Exception) {
            Resource.Failure(e.message ?: "Error al consultar la papelera")
        }

    override suspend fun restore(id: String): Resource<Category> {
        val result = try {
            ResponseToRequest.send { remoteDataSource.restore(id) }.asTrashResult()
        } catch (e: Exception) {
            Resource.Failure(e.message ?: "Error al restaurar la categoría")
        }

        if (result is Resource.Success) {
            //la categoría vuelve a la caché local; el Flow de Room refresca el listado activo
            localDataSource.create(result.data.toCategoryEntity())
        }
        return result
    }
}
