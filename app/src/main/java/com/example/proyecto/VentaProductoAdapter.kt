package com.example.proyecto

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.imageview.ShapeableImageView
import java.text.NumberFormat
import java.util.Locale

data class ProductoVentaItem(
    val producto: Producto,
    var cantidad: Int = 0
) {
    val subtotal: Double get() = producto.precio * cantidad
}

class VentaProductoAdapter(
    private var items: List<ProductoVentaItem>,
    private val onCantidadChanged: () -> Unit
) : RecyclerView.Adapter<VentaProductoAdapter.ViewHolder>() {

    private var filteredList: MutableList<ProductoVentaItem> = items.toMutableList()

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvNombre: TextView = itemView.findViewById(R.id.tvNombre)
        private val tvPrecioUnitario: TextView = itemView.findViewById(R.id.tvPrecioUnitario)
        private val tvCantidad: TextView = itemView.findViewById(R.id.tvCantidad)
        private val tvSubtotal: TextView = itemView.findViewById(R.id.tvSubtotal)
        private val btnMenos: View = itemView.findViewById(R.id.btnMenos)
        private val btnMas: View = itemView.findViewById(R.id.btnMas)

        fun bind(item: ProductoVentaItem) {
            val fmt = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-MX"))
            tvNombre.text = item.producto.nombre
            tvPrecioUnitario.text = fmt.format(item.producto.precio)
            tvCantidad.text = item.cantidad.toString()
            tvSubtotal.text = if (item.cantidad > 0) fmt.format(item.subtotal) else ""

            btnMenos.setOnClickListener {
                if (item.cantidad > 0) {
                    item.cantidad--
                    tvCantidad.text = item.cantidad.toString()
                    tvSubtotal.text = if (item.cantidad > 0) fmt.format(item.subtotal) else ""
                    onCantidadChanged()
                }
            }

            btnMas.setOnClickListener {
                if (item.cantidad < item.producto.cantidad) {
                    item.cantidad++
                    tvCantidad.text = item.cantidad.toString()
                    tvSubtotal.text = fmt.format(item.subtotal)
                    onCantidadChanged()
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_producto_seleccion, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount() = filteredList.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(filteredList[position])
    }

    fun filter(query: String) {
        filteredList = if (query.isBlank()) {
            items.toMutableList()
        } else {
            items.filter {
                it.producto.nombre.contains(query, ignoreCase = true)
            }.toMutableList()
        }
        notifyDataSetChanged()
    }

    fun updateData(newItems: List<ProductoVentaItem>) {
        items = newItems
        filteredList = newItems.toMutableList()
        notifyDataSetChanged()
    }

    fun getSelectedItems(): List<ProductoVentaItem> = items.filter { it.cantidad > 0 }

    fun getTotal(): Double = items.sumOf { it.subtotal }
}
