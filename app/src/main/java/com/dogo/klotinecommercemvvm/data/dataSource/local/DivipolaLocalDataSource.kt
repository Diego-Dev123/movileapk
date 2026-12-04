package com.dogo.klotinecommercemvvm.data.dataSource.local

import com.dogo.klotinecommercemvvm.domain.model.Department

interface DivipolaLocalDataSource {

    suspend fun getDepartments(): List<Department>
}
