package com.example.proyecto.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "inventarios")
data class InventarioEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nombre: String,
    val categoria: String
)
