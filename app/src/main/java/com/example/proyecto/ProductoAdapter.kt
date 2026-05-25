package com.example.proyecto

import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import java.io.File
import java.text.NumberFormat
import java.util.Locale

class ProductoAdapter(
    private val productos: List<Producto>,
    private val onLongClick: (Producto) -> Unit
) : RecyclerView.Adapter<ProductoAdapter.ViewHolder>() {

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val ivImagen: ImageView = itemView.findViewById(R.id.ivImagen)
        private val tvNombre: TextView = itemView.findViewById(R.id.tvNombre)
        private val tvCantidad: TextView = itemView.findViewById(R.id.tvCantidad)
        private val tvPrecio: TextView = itemView.findViewById(R.id.tvPrecio)
        private val vStockIndicator: View = itemView.findViewById(R.id.vStockIndicator)

        fun bind(producto: Producto) {
            tvNombre.text = producto.nombre
            tvCantidad.text = "Cantidad: ${producto.cantidad}"
            val formato = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-MX"))
            tvPrecio.text = formato.format(producto.precio)

            cargarImagen(producto.imagenUri, ivImagen)

            val color = when {
                producto.cantidad <= 0 -> ContextCompat.getColor(itemView.context, android.R.color.holo_red_dark)
                producto.cantidad < 5 -> ContextCompat.getColor(itemView.context, android.R.color.holo_orange_dark)
                else -> ContextCompat.getColor(itemView.context, android.R.color.holo_green_dark)
            }
            val bg = vStockIndicator.background.mutate()
            if (bg is GradientDrawable) {
                bg.setColor(color)
            }

            itemView.setOnLongClickListener {
                onLongClick(producto)
                true
            }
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
            .inflate(R.layout.item_producto, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount() = productos.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(productos[position])
    }
}
