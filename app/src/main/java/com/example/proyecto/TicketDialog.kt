package com.example.proyecto

import android.app.Dialog
import android.os.Bundle
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.DialogFragment
import com.google.android.material.button.MaterialButton
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TicketDialog : DialogFragment() {

    private var productos: List<ProductoVentaItem> = emptyList()
    private var total: Double = 0.0
    private var onConfirmar: (() -> Unit)? = null

    fun setData(productos: List<ProductoVentaItem>, total: Double): TicketDialog {
        this.productos = productos
        this.total = total
        return this
    }

    fun setOnConfirmarListener(listener: () -> Unit): TicketDialog {
        this.onConfirmar = listener
        return this
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val builder = AlertDialog.Builder(requireContext())
        val view = layoutInflater.inflate(R.layout.dialog_ticket, null)

        val tvFecha = view.findViewById<TextView>(R.id.tvFecha)
        val llProductos = view.findViewById<LinearLayout>(R.id.llProductos)
        val tvTotalTicket = view.findViewById<TextView>(R.id.tvTotalTicket)
        val btnCerrarTicket = view.findViewById<MaterialButton>(R.id.btnCerrarTicket)

        val fmt = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-MX"))
        val dateFmt = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault())

        tvFecha.text = "Fecha: ${dateFmt.format(Date())}"
        tvTotalTicket.text = fmt.format(total)

        for (item in productos) {
            val row = layoutInflater.inflate(R.layout.item_ticket_producto, llProductos, false)
            row.findViewById<TextView>(R.id.tvItemNombre).text = item.producto.nombre
            row.findViewById<TextView>(R.id.tvItemCantidad).text = "x${item.cantidad}"
            row.findViewById<TextView>(R.id.tvItemSubtotal).text = fmt.format(item.subtotal)
            llProductos.addView(row)
        }

        btnCerrarTicket.setOnClickListener {
            isCancelable = false
            onConfirmar?.invoke()
            dismiss()
        }

        builder.setView(view)
        return builder.create()
    }

    override fun onStart() {
        super.onStart()
        dialog?.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }
}
