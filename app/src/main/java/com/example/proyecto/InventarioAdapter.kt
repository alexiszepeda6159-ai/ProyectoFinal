package com.example.proyecto

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class InventarioAdapter(
    private var inventarios: List<Inventario>,
    private val onClick: (Inventario) -> Unit,
    private val onLongClick: (Inventario) -> Unit
) : RecyclerView.Adapter<InventarioAdapter.ViewHolder>() {

    private var filteredList: MutableList<Inventario> = inventarios.toMutableList()

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvNombre: TextView = itemView.findViewById(R.id.tvNombre)
        private val tvCategoria: TextView = itemView.findViewById(R.id.tvCategoria)

        fun bind(inventario: Inventario) {
            tvNombre.text = inventario.nombre
            tvCategoria.text = inventario.categoria
            itemView.setOnClickListener { onClick(inventario) }
            itemView.setOnLongClickListener {
                onLongClick(inventario)
                true
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_inventario, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount() = filteredList.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(filteredList[position])
    }

    fun filter(query: String, categoria: String?) {
        filteredList = inventarios.filter { inv ->
            val matchesQuery = inv.nombre.contains(query, ignoreCase = true)
            val matchesCategory = categoria == null || inv.categoria.equals(categoria, ignoreCase = true)
            matchesQuery && matchesCategory
        }.toMutableList()
        notifyDataSetChanged()
    }

    fun updateData(newList: List<Inventario>) {
        inventarios = newList
        filteredList = newList.toMutableList()
        notifyDataSetChanged()
    }
}
