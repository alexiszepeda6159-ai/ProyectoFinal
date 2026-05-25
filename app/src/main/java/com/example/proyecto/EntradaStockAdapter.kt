package com.example.proyecto

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton

class EntradaStockAdapter(
    private val productos: List<Producto>,
    private val onEditar: (Producto) -> Unit
) : RecyclerView.Adapter<EntradaStockAdapter.ViewHolder>() {

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvNombre: TextView = itemView.findViewById(R.id.tvEntradaNombre)
        private val tvStockActual: TextView = itemView.findViewById(R.id.tvEntradaStockActual)
        private val btnEditar: MaterialButton = itemView.findViewById(R.id.btnEntradaEditar)

        fun bind(producto: Producto) {
            tvNombre.text = producto.nombre
            tvStockActual.text = "Stock actual: ${producto.cantidad} uds"
            btnEditar.setOnClickListener { onEditar(producto) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_entrada_stock, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount() = productos.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(productos[position])
    }
}
