package com.dogo.klotinecommercemvvm.data.dataSource.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

// Copia local de las direcciones del usuario: la lista se muestra al instante y sin conexión.
// Los campos de DIVIPOLA y coordenadas son nulos en direcciones creadas antes del mapa.
@Entity(tableName = "address")
data class AddressEntity(
    @PrimaryKey var id: String = "",
    @ColumnInfo(name = "address") var address: String = "",
    @ColumnInfo(name = "neighborhood") var neighborhood: String? = null,
    @ColumnInfo(name = "id_user") var idUser: String = "",
    @ColumnInfo(name = "department_code") var departmentCode: String? = null,
    @ColumnInfo(name = "department") var department: String? = null,
    @ColumnInfo(name = "municipality_code") var municipalityCode: String? = null,
    @ColumnInfo(name = "municipality") var municipality: String? = null,
    @ColumnInfo(name = "latitude") var latitude: Double? = null,
    @ColumnInfo(name = "longitude") var longitude: Double? = null
)
