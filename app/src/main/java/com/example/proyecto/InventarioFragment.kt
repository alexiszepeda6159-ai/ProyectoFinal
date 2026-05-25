package com.example.proyecto

import android.content.Intent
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
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.widget.SearchView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup

class InventarioFragment : Fragment() {

    private lateinit var rvInventarios: RecyclerView
    private lateinit var tvEmpty: TextView
    private lateinit var searchView: SearchView
    private lateinit var chipGroup: ChipGroup
    private var adapter: InventarioAdapter? = null
    private var selectedCategory: String? = null

    private lateinit var rvAlertas: RecyclerView
    private lateinit var tvAlertasEmpty: TextView
    private lateinit var tvAlertaCount: TextView
    private var alertaAdapter: AlertaStockAdapter? = null

    private val crearInventarioLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            actualizarLista()
            actualizarAlertas()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_inventario, container, false)

        rvInventarios = view.findViewById(R.id.rvInventarios)
        tvEmpty = view.findViewById(R.id.tvEmpty)
        searchView = view.findViewById(R.id.searchInventario)
        val boldHint = SpannableString("Buscar")
        boldHint.setSpan(StyleSpan(Typeface.BOLD), 0, boldHint.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        searchView.queryHint = boldHint
        configurarSearchView(searchView)
        chipGroup = view.findViewById(R.id.chipGroupCategorias)

        rvAlertas = view.findViewById(R.id.rvAlertasStock)
        tvAlertasEmpty = view.findViewById(R.id.tvAlertasEmpty)
        tvAlertaCount = view.findViewById(R.id.tvAlertaCount)

        val btnAdd = view.findViewById<View>(R.id.btnAddInventario)
        val btnDelete = view.findViewById<View>(R.id.btnDeleteInventario)

        btnAdd.setOnClickListener {
            crearInventarioLauncher.launch(Intent(requireContext(), CrearInventarioActivity::class.java))
        }

        btnDelete.setOnClickListener {
            mostrarDialogoEliminar()
        }

        rvInventarios.layoutManager = LinearLayoutManager(requireContext())
        rvAlertas.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)

        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?) = false
            override fun onQueryTextChange(query: String?): Boolean {
                adapter?.filter(query ?: "", selectedCategory)
                actualizarVisibilidad()
                return true
            }
        })

        return view
    }

    override fun onResume() {
        super.onResume()
        actualizarLista()
        actualizarAlertas()
    }

    private fun actualizarLista() {
        val lista = DataManager.inventarios.toList()
        cargarChips()
        if (adapter == null) {
            adapter = InventarioAdapter(
                inventarios = lista,
                onClick = { inv ->
                    val intent = Intent(requireContext(), DetalleInventarioActivity::class.java)
                    intent.putExtra(DetalleInventarioActivity.EXTRA_INVENTARIO_ID, inv.id)
                    intent.putExtra(DetalleInventarioActivity.EXTRA_INVENTARIO_NOMBRE, inv.nombre)
                    startActivity(intent)
                },
                onLongClick = { inv ->
                    AlertDialog.Builder(requireContext())
                        .setTitle("Eliminar inventario")
                        .setMessage("${getString(R.string.confirmar_eliminar)} \"${inv.nombre}\"?")
                        .setPositiveButton(getString(R.string.si)) { _, _ ->
                            DataManager.removeInventario(inv.id)
                            actualizarLista()
                            actualizarAlertas()
                        }
                        .setNegativeButton(getString(R.string.no), null)
                        .show()
                }
            )
            rvInventarios.adapter = adapter
        } else {
            adapter?.updateData(lista)
            adapter?.filter(searchView.query.toString(), selectedCategory)
        }
        actualizarVisibilidad()
    }

    private fun actualizarVisibilidad() {
        val count = adapter?.itemCount ?: 0
        if (count == 0) {
            rvInventarios.visibility = View.GONE
            tvEmpty.visibility = View.VISIBLE
        } else {
            rvInventarios.visibility = View.VISIBLE
            tvEmpty.visibility = View.GONE
        }
    }

    private fun cargarChips() {
        chipGroup.setOnCheckedStateChangeListener(null)
        chipGroup.removeAllViews()

        val categorias = DataManager.inventarios.map { it.categoria }.distinct().sorted()
        if (categorias.isEmpty()) return

        val bgSelector = ContextCompat.getColorStateList(requireContext(), R.color.chip_background_selector)
        val textSelector = ContextCompat.getColorStateList(requireContext(), R.color.chip_text_selector)
        val strokeSelector = ContextCompat.getColorStateList(requireContext(), R.color.chip_stroke_selector)

        val chipTodas = Chip(requireContext()).apply {
            text = "Todas"
            isCheckable = true
            isChecked = selectedCategory == null
            chipBackgroundColor = bgSelector
            chipStrokeColor = strokeSelector
            chipStrokeWidth = 1f
            setTextColor(textSelector)
            checkedIcon = null
        }
        chipGroup.addView(chipTodas)

        for (cat in categorias) {
            val chip = Chip(requireContext()).apply {
                text = cat
                isCheckable = true
                isChecked = cat == selectedCategory
                chipBackgroundColor = bgSelector
                chipStrokeColor = strokeSelector
                chipStrokeWidth = 1f
                setTextColor(textSelector)
                checkedIcon = null
            }
            chipGroup.addView(chip)
        }

        chipGroup.setOnCheckedStateChangeListener { group, checkedIds ->
            if (checkedIds.isEmpty()) {
                selectedCategory = null
                chipTodas.isChecked = true
            } else {
                val checkedChip = group.findViewById<Chip>(checkedIds[0])
                selectedCategory = if (checkedChip == chipTodas) null else checkedChip.text.toString()
            }
            adapter?.filter(searchView.query.toString(), selectedCategory)
            actualizarVisibilidad()
        }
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

    private fun actualizarAlertas() {
        val alertas = DataManager.getLowStockProductos()
        if (alertas.isEmpty()) {
            rvAlertas.visibility = View.GONE
            tvAlertasEmpty.visibility = View.VISIBLE
            tvAlertaCount.text = ""
        } else {
            tvAlertasEmpty.visibility = View.GONE
            rvAlertas.visibility = View.VISIBLE
            tvAlertaCount.text = "${alertas.size} producto(s)"
            if (alertaAdapter == null) {
                alertaAdapter = AlertaStockAdapter(alertas)
                rvAlertas.adapter = alertaAdapter
            } else {
                alertaAdapter?.updateData(alertas)
            }
        }
    }

    private fun mostrarDialogoEliminar() {
        val lista = DataManager.inventarios.toList()
        if (lista.isEmpty()) {
            android.widget.Toast.makeText(requireContext(), "No hay inventarios para eliminar", android.widget.Toast.LENGTH_SHORT).show()
            return
        }
        val nombres = lista.map { it.nombre }.toTypedArray()
        AlertDialog.Builder(requireContext())
            .setTitle("Selecciona un inventario para eliminar")
            .setItems(nombres) { _, which ->
                val inv = lista[which]
                AlertDialog.Builder(requireContext())
                    .setTitle("Eliminar inventario")
                    .setMessage("${getString(R.string.confirmar_eliminar)} \"${inv.nombre}\"?")
                    .setPositiveButton(getString(R.string.si)) { _, _ ->
                        DataManager.removeInventario(inv.id)
                        actualizarLista()
                        actualizarAlertas()
                    }
                    .setNegativeButton(getString(R.string.no), null)
                    .show()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
}
