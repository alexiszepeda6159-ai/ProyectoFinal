package com.example.proyecto

import android.content.Context
import com.example.proyecto.data.AppDatabase
import com.example.proyecto.data.entities.InventarioEntity
import com.example.proyecto.data.entities.ProductoEntity
import kotlinx.coroutines.runBlocking

data class Inventario(
    val id: Int,
    val nombre: String,
    val categoria: String
)

data class Producto(
    val id: Int,
    val nombre: String,
    val cantidad: Int,
    val precio: Double,
    val imagenUri: String? = null
)

private fun InventarioEntity.toDomain() = Inventario(id, nombre, categoria)
private fun Inventario.toEntity() = InventarioEntity(id, nombre, categoria)

private fun ProductoEntity.toDomain() = Producto(id, nombre, cantidad, precio, imagenUri)
private fun Producto.toEntity(inventarioId: Int) = ProductoEntity(id, inventarioId, nombre, cantidad, precio, imagenUri)

object DataManager {

    private var db: AppDatabase? = null
    private val _inventarios = mutableListOf<Inventario>()
    private val _productosMap = mutableMapOf<Int, MutableList<Producto>>()
    private var nextInventarioId = 1
    private var nextProductoId = 1

    val inventarios: List<Inventario> get() = _inventarios.toList()

    fun init(context: Context) {
        if (db != null) return
        db = AppDatabase.getInstance(context)
        runBlocking {
            val entities = db!!.inventarioDao().getAll()
            _inventarios.clear()
            _inventarios.addAll(entities.map { it.toDomain() })
            nextInventarioId = (_inventarios.maxOfOrNull { it.id } ?: 0) + 1

            val allProducts = db!!.productoDao().getAll()
            _productosMap.clear()
            for (prod in allProducts) {
                _productosMap.getOrPut(prod.inventarioId) { mutableListOf() }.add(prod.toDomain())
            }
            nextProductoId = (allProducts.maxOfOrNull { it.id } ?: 0) + 1
        }
    }

    fun addInventario(nombre: String, categoria: String): Inventario {
        val inv = Inventario(nextInventarioId++, nombre, categoria)
        _inventarios.add(inv)
        _productosMap[inv.id] = mutableListOf()
        runBlocking {
            db!!.inventarioDao().insert(inv.toEntity())
        }
        return inv
    }

    fun removeInventario(id: Int) {
        _inventarios.removeAll { it.id == id }
        _productosMap.remove(id)
        runBlocking {
            db!!.inventarioDao().deleteById(id)
            db!!.productoDao().deleteByInventarioId(id)
        }
    }

    fun getProductos(inventarioId: Int): List<Producto> =
        _productosMap[inventarioId]?.toList() ?: emptyList()

    fun addProducto(
        inventarioId: Int,
        nombre: String,
        cantidad: Int,
        precio: Double,
        imagenUri: String?
    ): Producto {
        val prod = Producto(nextProductoId++, nombre, cantidad, precio, imagenUri)
        _productosMap.getOrPut(inventarioId) { mutableListOf() }.add(prod)
        runBlocking {
            db!!.productoDao().insert(prod.toEntity(inventarioId))
        }
        return prod
    }

    fun removeProducto(inventarioId: Int, productoId: Int) {
        _productosMap[inventarioId]?.removeAll { it.id == productoId }
        runBlocking {
            db!!.productoDao().deleteById(productoId)
        }
    }

    fun getAllProductos(): List<Producto> =
        _productosMap.values.flatten()

    fun updateProductoCantidad(productoId: Int, nuevaCantidad: Int) {
        for ((_, productos) in _productosMap) {
            val idx = productos.indexOfFirst { it.id == productoId }
            if (idx != -1) {
                productos[idx] = productos[idx].copy(cantidad = nuevaCantidad)
                break
            }
        }
        runBlocking {
            db!!.productoDao().updateCantidad(productoId, nuevaCantidad)
        }
    }

    fun updateProductoStockAndPrice(productoId: Int, nuevoStock: Int, nuevoPrecio: Double) {
        for ((_, productos) in _productosMap) {
            val idx = productos.indexOfFirst { it.id == productoId }
            if (idx != -1) {
                productos[idx] = productos[idx].copy(cantidad = nuevoStock, precio = nuevoPrecio)
                break
            }
        }
        runBlocking {
            db!!.productoDao().updateStockAndPrice(productoId, nuevoStock, nuevoPrecio)
        }
    }

    fun getProductoById(productoId: Int): Producto? {
        for ((_, productos) in _productosMap) {
            val prod = productos.find { it.id == productoId }
            if (prod != null) return prod
        }
        return null
    }

    fun getLowStockProductos(umbral: Int = 3): List<AlertaStockItem> {
        val inventarioMap = _inventarios.associateBy { it.id }
        val resultado = mutableListOf<AlertaStockItem>()
        for ((invId, productos) in _productosMap) {
            val categoria = inventarioMap[invId]?.categoria ?: "General"
            for (prod in productos) {
                if (prod.cantidad <= umbral) {
                    resultado.add(AlertaStockItem(prod, categoria))
                }
            }
        }
        return resultado.sortedBy { it.producto.nombre }
    }
}

data class AlertaStockItem(
    val producto: Producto,
    val categoria: String
)
