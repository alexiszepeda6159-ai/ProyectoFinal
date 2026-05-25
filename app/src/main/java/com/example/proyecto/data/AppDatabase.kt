package com.example.proyecto.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.proyecto.data.dao.InventarioDao
import com.example.proyecto.data.dao.ProductoDao
import com.example.proyecto.data.dao.UsuarioDao
import com.example.proyecto.data.dao.VentaDao
import com.example.proyecto.data.entities.InventarioEntity
import com.example.proyecto.data.entities.ProductoEntity
import com.example.proyecto.data.entities.UsuarioEntity
import com.example.proyecto.data.entities.VentaEntity
import com.example.proyecto.data.entities.VentaProductoEntity

@Database(
    entities = [
        InventarioEntity::class,
        ProductoEntity::class,
        UsuarioEntity::class,
        VentaEntity::class,
        VentaProductoEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun inventarioDao(): InventarioDao
    abstract fun productoDao(): ProductoDao
    abstract fun usuarioDao(): UsuarioDao
    abstract fun ventaDao(): VentaDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "proyecto_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
