package com.example.proyecto.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.proyecto.data.entities.InventarioEntity

@Dao
interface InventarioDao {

    @Query("SELECT * FROM inventarios ORDER BY nombre ASC")
    suspend fun getAll(): List<InventarioEntity>

    @Query("SELECT * FROM inventarios WHERE id = :id")
    suspend fun getById(id: Int): InventarioEntity?

    @Insert
    suspend fun insert(inventario: InventarioEntity): Long

    @Query("DELETE FROM inventarios WHERE id = :id")
    suspend fun deleteById(id: Int)
}
