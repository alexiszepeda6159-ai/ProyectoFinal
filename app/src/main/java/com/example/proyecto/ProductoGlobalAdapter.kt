package com.example.proyecto

import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.io.File
import java.text.NumberFormat
import java.util.Locale

class ProductoGlobalAdapter(
    private var productos: List<Producto>
) : RecyclerView.Adapter<ProductoGlobalAdapter.ViewHolder>() {

    private var filteredList: MutableList<Producto> = productos.toMutableList()

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val ivImagen: ImageView = itemView.findViewById(R.id.ivImagen)
        private val tvNombre: TextView = itemView.findViewById(R.id.tvNombre)
        private val tvPrecio: TextView = itemView.findViewById(R.id.tvPrecio)

        fun bind(producto: Producto) {
            tvNombre.text = producto.nombre
            val formato = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-MX"))
            tvPrecio.text = formato.format(producto.precio)
            cargarImagen(producto.imagenUri, ivImagen)
        }
    }

    private fun cargarImagen(uriStr: String?, imageView: ImageView) {
        if (uriStr.isNullOrBlank()) {
            imageView.setImageResource(R.drawable.ic_camera)
            return
        }
        try {
            val uri = Uri.parse(uriStr)
            if (uri.scheme == "file") {
                val file = File(uri.path!!)
                if (file.exists()) {
                    imageView.setImageURI(uri)
                } else {
                    imageView.setImageResource(R.drawable.ic_camera)
                }
            } else {
                imageView.setImageURI(uri)
            }
        } catch (e: Exception) {
            imageView.setImageResource(R.drawable.ic_camera)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_producto_tienda, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount() = filteredList.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(filteredList[position])
    }

    fun filter(query: String) {
        filteredList = if (query.isBlank()) {
            productos.toMutableList()
        } else {
            productos.filter {
                it.nombre.contains(query, ignoreCase = true)
            }.toMutableList()
        }
        notifyDataSetChanged()
    }

    fun updateData(newList: List<Producto>) {
        productos = newList
        filteredList = newList.toMutableList()
        notifyDataSetChanged()
    }
}
