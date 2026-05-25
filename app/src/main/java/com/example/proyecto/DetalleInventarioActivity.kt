package com.example.proyecto

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.snackbar.Snackbar

class DetalleInventarioActivity : AppCompatActivity() {

    private fun snackbarForzado(view: android.view.View, mensaje: String): Snackbar {
        return Snackbar.make(view, mensaje, Snackbar.LENGTH_SHORT).also {
            it.setBackgroundTint(ContextCompat.getColor(this, R.color.dark_blue))
            it.setTextColor(Color.WHITE)
        }
    }

    private var inventarioId = -1
    private var inventarioNombre = ""
    private lateinit var rvProductos: RecyclerView
    private lateinit var tvEmpty: TextView
    private var adapter: ProductoAdapter? = null

    private val agregarObjetoLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            actualizarLista()
        }
    }

    private val entradaStockLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            actualizarLista()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detalle_inventario)

        DataManager.init(this)

        inventarioId = intent.getIntExtra(EXTRA_INVENTARIO_ID, -1)
        inventarioNombre = intent.getStringExtra(EXTRA_INVENTARIO_NOMBRE) ?: ""

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        rvProductos = findViewById(R.id.rvProductos)
        tvEmpty = findViewById(R.id.tvEmpty)

        val btnEntradaStock = findViewById<MaterialButton>(R.id.btnEntradaStock)
        btnEntradaStock.setOnClickListener {
            val intent = Intent(this, EntradaStockActivity::class.java)
            intent.putExtra(EXTRA_INVENTARIO_ID, inventarioId)
            entradaStockLauncher.launch(intent)
        }

        toolbar.title = "Tienda"
        toolbar.setNavigationOnClickListener { finish() }

        toolbar.setOnMenuItemClickListener { menuItem ->
            when (menuItem.itemId) {
                R.id.action_add -> {
                    val intent = Intent(this, CrearObjetoActivity::class.java)
                    intent.putExtra(EXTRA_INVENTARIO_ID, inventarioId)
                    agregarObjetoLauncher.launch(intent)
                    true
                }
                R.id.action_delete -> {
                    mostrarDialogoEliminar()
                    true
                }
                else -> false
            }
        }

        rvProductos.layoutManager = LinearLayoutManager(this)
        actualizarLista()
    }

    override fun onResume() {
        super.onResume()
        actualizarLista()
    }

    private fun actualizarLista() {
        val lista = DataManager.getProductos(inventarioId)
        if (lista.isEmpty()) {
            rvProductos.visibility = android.view.View.GONE
            tvEmpty.visibility = android.view.View.VISIBLE
        } else {
            rvProductos.visibility = android.view.View.VISIBLE
            tvEmpty.visibility = android.view.View.GONE
            adapter = ProductoAdapter(
                productos = lista,
                onLongClick = { prod ->
                    val rootView = findViewById<android.view.View>(android.R.id.content)
                    AlertDialog.Builder(this)
                        .setTitle("Eliminar producto")
                        .setMessage("${getString(R.string.confirmar_eliminar)} \"${prod.nombre}\"?")
                        .setPositiveButton(getString(R.string.si)) { _, _ ->
                            DataManager.removeProducto(inventarioId, prod.id)
                            actualizarLista()
                            snackbarForzado(rootView, "Producto \"${prod.nombre}\" eliminado").show()
                        }
                        .setNegativeButton(getString(R.string.no), null)
                        .show()
                }
            )
            rvProductos.adapter = adapter
        }
    }

    private fun mostrarDialogoEliminar() {
        val lista = DataManager.getProductos(inventarioId)
        if (lista.isEmpty()) {
            val rootView = findViewById<android.view.View>(android.R.id.content)
            snackbarForzado(rootView, "No hay productos para eliminar").show()
            return
        }
        val nombres = lista.map { it.nombre }.toTypedArray()
        AlertDialog.Builder(this)
            .setTitle("Selecciona un producto para eliminar")
            .setItems(nombres) { _, which ->
                val prod = lista[which]
                val rootView = findViewById<android.view.View>(android.R.id.content)
                AlertDialog.Builder(this)
                    .setTitle("Eliminar producto")
                    .setMessage("${getString(R.string.confirmar_eliminar)} \"${prod.nombre}\"?")
                    .setPositiveButton(getString(R.string.si)) { _, _ ->
                        DataManager.removeProducto(inventarioId, prod.id)
                        actualizarLista()
                        snackbarForzado(rootView, "Producto \"${prod.nombre}\" eliminado").show()
                    }
                    .setNegativeButton(getString(R.string.no), null)
                    .show()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    companion object {
        const val EXTRA_INVENTARIO_ID = "inventario_id"
        const val EXTRA_INVENTARIO_NOMBRE = "inventario_nombre"
    }
}
