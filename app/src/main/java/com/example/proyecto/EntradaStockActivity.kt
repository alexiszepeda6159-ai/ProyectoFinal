package com.example.proyecto

import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.snackbar.Snackbar
import java.text.NumberFormat
import java.util.Locale

class EntradaStockActivity : AppCompatActivity() {

    private fun snackbarForzado(view: android.view.View, mensaje: String): Snackbar {
        return Snackbar.make(view, mensaje, Snackbar.LENGTH_SHORT).also {
            it.setBackgroundTint(ContextCompat.getColor(this, R.color.dark_blue))
            it.setTextColor(Color.WHITE)
        }
    }

    private var inventarioId = -1
    private lateinit var rvProductos: RecyclerView
    private lateinit var tvEmpty: TextView
    private var adapter: EntradaStockAdapter? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_entrada_stock)

        DataManager.init(this)

        inventarioId = intent.getIntExtra(DetalleInventarioActivity.EXTRA_INVENTARIO_ID, -1)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        rvProductos = findViewById(R.id.rvEntradaProductos)
        tvEmpty = findViewById(R.id.tvEmpty)

        toolbar.title = "Tienda"
        toolbar.setNavigationOnClickListener { finish() }

        findViewById<com.google.android.material.button.MaterialButton>(R.id.btnFinalizar)
            .setOnClickListener { finish() }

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
            adapter = EntradaStockAdapter(lista) { producto ->
                mostrarDialogoEditar(producto)
            }
            rvProductos.adapter = adapter
        }
    }

    private fun mostrarDialogoEditar(producto: Producto) {
        val formato = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-MX"))
        val dialog = Dialog(this)
        dialog.setContentView(R.layout.dialog_entrada_stock)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        val tvTitulo = dialog.findViewById<TextView>(R.id.tvDialogEntradaTitulo)
        val tvInfoActual = dialog.findViewById<TextView>(R.id.tvDialogEntradaInfo)
        val etAgregar = dialog.findViewById<EditText>(R.id.etDialogAgregarCantidad)
        val etPrecio = dialog.findViewById<EditText>(R.id.etDialogNuevoPrecio)
        val btnCancelar = dialog.findViewById<MaterialButton>(R.id.btnCancelar)
        val btnGuardar = dialog.findViewById<MaterialButton>(R.id.btnGuardar)

        tvTitulo.text = producto.nombre
        tvInfoActual.text = "Stock actual: ${producto.cantidad} uds | Precio actual: ${formato.format(producto.precio)}"
        etPrecio.setText(producto.precio.toBigDecimal().toPlainString())

        btnCancelar.setOnClickListener { dialog.dismiss() }

        btnGuardar.setOnClickListener {
            val agregarStr = etAgregar.text.toString()
            val precioStr = etPrecio.text.toString()
            if (agregarStr.isBlank() || precioStr.isBlank()) {
                snackbarForzado(rvProductos, "Completa todos los campos").show()
                return@setOnClickListener
            }
            val agregar = agregarStr.toIntOrNull()
            val nuevoPrecio = precioStr.toDoubleOrNull()
            if (agregar == null || agregar <= 0 || nuevoPrecio == null || nuevoPrecio <= 0) {
                snackbarForzado(rvProductos, "Valores inválidos").show()
                return@setOnClickListener
            }
            val nuevoStock = producto.cantidad + agregar
            DataManager.updateProductoStockAndPrice(producto.id, nuevoStock, nuevoPrecio)
            actualizarLista()
            dialog.dismiss()
            snackbarForzado(rvProductos, "${producto.nombre}: +$agregar uds, precio actualizado").show()
        }

        dialog.show()
    }
}
