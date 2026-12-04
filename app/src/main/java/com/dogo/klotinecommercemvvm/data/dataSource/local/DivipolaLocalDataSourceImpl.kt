package com.dogo.klotinecommercemvvm.data.dataSource.local

import android.content.Context
import com.dogo.klotinecommercemvvm.domain.model.Department
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

// Lee assets/divipola.json (33 departamentos, 1.122 municipios con su código DANE) una sola vez y lo guarda en memoria:
// la lista funciona sin conexión y no depende de ningún servicio externo.
class DivipolaLocalDataSourceImpl(private val context: Context) : DivipolaLocalDataSource {

    private val mutex = Mutex()

    @Volatile
    private var cache: List<Department>? = null

    override suspend fun getDepartments(): List<Department> {
        cache?.let { return it }
        return mutex.withLock {
            cache ?: withContext(Dispatchers.IO) {
                context.assets.open(FILE_NAME).bufferedReader(Charsets.UTF_8).use { reader ->
                    val type = object : TypeToken<List<Department>>() {}.type
                    Gson().fromJson<List<Department>>(reader, type)
                }
            }.also { cache = it }
        }
    }

    private companion object {
        const val FILE_NAME = "divipola.json"
    }
}
