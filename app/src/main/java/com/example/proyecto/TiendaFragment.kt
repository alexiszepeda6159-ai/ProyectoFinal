package com.example.proyecto

import android.graphics.PorterDuff
import android.graphics.Typeface
import android.os.Bundle
import android.text.SpannableString
import android.text.Spanned
import android.text.style.StyleSpan
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import androidx.appcompat.widget.SearchView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class TiendaFragment : Fragment() {

    private lateinit var rvProductos: RecyclerView
    private lateinit var tvEmpty: View
    private lateinit var searchView: SearchView
    private var adapter: ProductoGlobalAdapter? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_tienda, container, false)
        rvProductos = view.findViewById(R.id.rvProductosGlobal)
        tvEmpty = view.findViewById(R.id.tvEmpty)
        searchView = view.findViewById(R.id.searchTienda)
        val boldHint = SpannableString("Buscar")
        boldHint.setSpan(StyleSpan(Typeface.BOLD), 0, boldHint.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        searchView.queryHint = boldHint
        configurarSearchView(searchView)

        rvProductos.layoutManager = LinearLayoutManager(requireContext())

        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?) = false
            override fun onQueryTextChange(query: String?): Boolean {
                adapter?.filter(query ?: "")
                actualizarVisibilidad()
                return true
            }
        })

        return view
    }

    override fun onResume() {
        super.onResume()
        actualizarLista()
    }

    private fun actualizarLista() {
        val lista = DataManager.getAllProductos()
        if (adapter == null) {
            adapter = ProductoGlobalAdapter(lista)
            rvProductos.adapter = adapter
        } else {
            adapter?.updateData(lista)
            adapter?.filter(searchView.query.toString())
        }
        actualizarVisibilidad()
    }

    private fun configurarSearchView(sv: SearchView) {
        val editText = sv.findViewById<EditText>(androidx.appcompat.R.id.search_src_text)
        editText.setTextColor(ContextCompat.getColor(requireContext(), R.color.black))
        editText.setHintTextColor(ContextCompat.getColor(requireContext(), R.color.black))
        val magIcon = sv.findViewById<ImageView>(androidx.appcompat.R.id.search_mag_icon)
        magIcon?.setColorFilter(
            ContextCompat.getColor(requireContext(), R.color.black),
            PorterDuff.Mode.SRC_IN
        )
    }

    private fun actualizarVisibilidad() {
        val count = adapter?.itemCount ?: 0
        if (count == 0) {
            rvProductos.visibility = View.GONE
            tvEmpty.visibility = View.VISIBLE
        } else {
            rvProductos.visibility = View.VISIBLE
            tvEmpty.visibility = View.GONE
        }
    }
}
