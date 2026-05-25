package com.example.proyecto.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.proyecto.data.entities.ProductoEntity

@Dao
interface ProductoDao {

    @Query("SELECT * FROM productos WHERE inventarioId = :inventarioId ORDER BY nombre ASC")
    suspend fun getByInventarioId(inventarioId: Int): List<ProductoEntity>

    @Query("SELECT * FROM productos ORDER BY nombre ASC")
    suspend fun getAll(): List<ProductoEntity>

    @Query("SELECT * FROM productos WHERE id = :id")
    suspend fun getById(id: Int): ProductoEntity?

    @Insert
    suspend fun insert(producto: ProductoEntity): Long

    @Query("DELETE FROM productos WHERE id = :id")
    suspend fun deleteById(id: Int)

    @Query("DELETE FROM productos WHERE inventarioId = :inventarioId")
    suspend fun deleteByInventarioId(inventarioId: Int)

    @Query("UPDATE productos SET cantidad = :cantidad WHERE id = :id")
    suspend fun updateCantidad(id: Int, cantidad: Int)

    @Query("UPDATE productos SET nombre = :nombre, cantidad = :cantidad, precio = :precio, imagenUri = :imagenUri WHERE id = :id")
    suspend fun update(id: Int, nombre: String, cantidad: Int, precio: Double, imagenUri: String?)

    @Query("UPDATE productos SET cantidad = :nuevaCantidad, precio = :nuevoPrecio WHERE id = :id")
    suspend fun updateStockAndPrice(id: Int, nuevaCantidad: Int, nuevoPrecio: Double)
}
