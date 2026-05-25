package com.example.proyecto

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class AlertaStockAdapter(
    private var items: List<AlertaStockItem>
) : RecyclerView.Adapter<AlertaStockAdapter.ViewHolder>() {

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvNombre: TextView = itemView.findViewById(R.id.tvAlertaNombre)
        private val tvCategoria: TextView = itemView.findViewById(R.id.tvAlertaCategoria)
        private val tvStock: TextView = itemView.findViewById(R.id.tvAlertaStock)

        fun bind(item: AlertaStockItem) {
            tvNombre.text = item.producto.nombre
            tvCategoria.text = item.categoria
            tvStock.text = item.producto.cantidad.toString()
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_alerta_stock, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount() = items.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position])
    }

    fun updateData(newItems: List<AlertaStockItem>) {
        items = newItems
        notifyDataSetChanged()
    }
}
