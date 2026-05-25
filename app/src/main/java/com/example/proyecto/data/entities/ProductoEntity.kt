package com.example.proyecto.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "productos")
data class ProductoEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val inventarioId: Int,
    val nombre: String,
    val cantidad: Int,
    val precio: Double,
    val imagenUri: String? = null
)
