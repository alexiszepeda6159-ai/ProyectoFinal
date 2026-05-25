package com.example.proyecto

import android.graphics.Color
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputEditText

class CrearInventarioActivity : AppCompatActivity() {

    private fun snackbarForzado(view: android.view.View, mensaje: String): Snackbar {
        return Snackbar.make(view, mensaje, Snackbar.LENGTH_SHORT).also {
            it.setBackgroundTint(ContextCompat.getColor(this, R.color.dark_blue))
            it.setTextColor(Color.WHITE)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_crear_inventario)

        DataManager.init(this)

        val etNombre = findViewById<TextInputEditText>(R.id.etNombre)
        val etCategoria = findViewById<TextInputEditText>(R.id.etCategoria)
        val btnCrear = findViewById<MaterialButton>(R.id.btnCrear)
        val rootView = findViewById<android.view.View>(android.R.id.content)

        btnCrear.setOnClickListener {
            val nombre = etNombre.text.toString().trim()
            val categoria = etCategoria.text.toString().trim()

            if (nombre.isEmpty() || categoria.isEmpty()) {
                snackbarForzado(rootView, "Completa todos los campos").show()
                return@setOnClickListener
            }

            DataManager.addInventario(nombre, categoria)
            setResult(RESULT_OK)
            finish()
        }
    }
}
