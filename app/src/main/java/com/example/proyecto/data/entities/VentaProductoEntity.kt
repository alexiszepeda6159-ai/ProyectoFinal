package com.example.proyecto.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "venta_productos")
data class VentaProductoEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val ventaId: Int,
    val productoId: Int,
    val nombre: String,
    val cantidad: Int,
    val precioUnitario: Double,
    val subtotal: Double
)
