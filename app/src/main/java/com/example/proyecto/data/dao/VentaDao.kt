package com.example.proyecto.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.proyecto.data.entities.VentaEntity
import com.example.proyecto.data.entities.VentaProductoEntity

@Dao
interface VentaDao {

    @Insert
    suspend fun insertVenta(venta: VentaEntity): Long

    @Insert
    suspend fun insertVentaProductos(productos: List<VentaProductoEntity>)

    @Query("SELECT * FROM ventas ORDER BY id DESC")
    suspend fun getAllVentas(): List<VentaEntity>

    @Query("SELECT * FROM venta_productos WHERE ventaId = :ventaId")
    suspend fun getProductosByVentaId(ventaId: Int): List<VentaProductoEntity>
}
