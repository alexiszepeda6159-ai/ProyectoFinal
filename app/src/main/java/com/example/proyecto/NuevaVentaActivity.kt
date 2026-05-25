package com.example.proyecto

import android.graphics.PorterDuff
import android.graphics.Typeface
import android.os.Bundle
import android.text.SpannableString
import android.text.Spanned
import android.text.style.StyleSpan
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import java.text.NumberFormat
import java.util.Locale

class NuevaVentaActivity : AppCompatActivity() {

    private lateinit var searchView: SearchView
    private lateinit var rvProductos: RecyclerView
    private lateinit var tvEmpty: TextView
    private lateinit var tvTotal: TextView
    private lateinit var btnRealizarVenta: MaterialButton
    private var adapter: VentaProductoAdapter? = null

    private val fmt = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-MX"))

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_nueva_venta)

        DataManager.init(this)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        toolbar.title = "Tienda"
        toolbar.setNavigationOnClickListener { finish() }

        searchView = findViewById(R.id.searchProductos)
        val boldHint = SpannableString("Buscar")
        boldHint.setSpan(StyleSpan(Typeface.BOLD), 0, boldHint.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        searchView.queryHint = boldHint
        configurarSearchView(searchView)
        rvProductos = findViewById(R.id.rvProductosBusqueda)
        tvEmpty = findViewById(R.id.tvEmpty)
        tvTotal = findViewById(R.id.tvTotal)
        btnRealizarVenta = findViewById(R.id.btnRealizarVenta)

        rvProductos.layoutManager = LinearLayoutManager(this)

        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?) = false
            override fun onQueryTextChange(query: String?): Boolean {
                adapter?.filter(query ?: "")
                actualizarVisibilidad()
                return true
            }
        })

        btnRealizarVenta.setOnClickListener {
            realizarVenta()
        }

        cargarProductos()
    }

    private fun cargarProductos() {
        val productos = DataManager.getAllProductos().filter { it.cantidad > 0 }
        val items = productos.map { ProductoVentaItem(it) }
        if (adapter == null) {
            adapter = VentaProductoAdapter(items) { actualizarTotal() }
            rvProductos.adapter = adapter
        } else {
            adapter?.updateData(items)
        }
        actualizarVisibilidad()
        actualizarTotal()
    }

    private fun configurarSearchView(sv: SearchView) {
        val editText = sv.findViewById<EditText>(androidx.appcompat.R.id.search_src_text)
        editText.setTextColor(ContextCompat.getColor(this, R.color.black))
        editText.setHintTextColor(ContextCompat.getColor(this, R.color.black))
        val magIcon = sv.findViewById<ImageView>(androidx.appcompat.R.id.search_mag_icon)
        magIcon?.setColorFilter(
            ContextCompat.getColor(this, R.color.black),
            PorterDuff.Mode.SRC_IN
        )
    }

    private fun actualizarVisibilidad() {
        val count = adapter?.itemCount ?: 0
        if (count == 0) {
            rvProductos.visibility = RecyclerView.GONE
            tvEmpty.visibility = TextView.VISIBLE
        } else {
            rvProductos.visibility = RecyclerView.VISIBLE
            tvEmpty.visibility = TextView.GONE
        }
    }

    private fun actualizarTotal() {
        val total = adapter?.getTotal() ?: 0.0
        tvTotal.text = fmt.format(total)
    }

    private fun realizarVenta() {
        val selected = adapter?.getSelectedItems() ?: emptyList()
        if (selected.isEmpty()) {
            tvTotal.error = "Selecciona al menos un producto"
            return
        }

        val total = adapter?.getTotal() ?: 0.0

        val dialog = TicketDialog()
            .setData(selected, total)
            .setOnConfirmarListener {
                for (item in selected) {
                    val nuevoStock = item.producto.cantidad - item.cantidad
                    DataManager.updateProductoCantidad(item.producto.id, nuevoStock)
                }
                finish()
            }
        dialog.show(supportFragmentManager, "TicketDialog")
    }
}
