package com.example.proyecto

import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.widget.ImageView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputEditText

class CrearObjetoActivity : AppCompatActivity() {

    private fun snackbarForzado(view: android.view.View, mensaje: String): Snackbar {
        return Snackbar.make(view, mensaje, Snackbar.LENGTH_SHORT).also {
            it.setBackgroundTint(ContextCompat.getColor(this, R.color.dark_blue))
            it.setTextColor(Color.WHITE)
        }
    }

    private var inventarioId = -1
    private var imagenUri: Uri? = null

    private val pickImageLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            findViewById<ImageView>(R.id.ivImagen).setImageURI(it)
            imagenUri = it
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_crear_objeto)

        DataManager.init(this)

        inventarioId = intent.getIntExtra(DetalleInventarioActivity.EXTRA_INVENTARIO_ID, -1)

        val cvImagen = findViewById<androidx.cardview.widget.CardView>(R.id.cvImagen)
        val etNombre = findViewById<TextInputEditText>(R.id.etNombre)
        val etCantidad = findViewById<TextInputEditText>(R.id.etCantidad)
        val etPrecio = findViewById<TextInputEditText>(R.id.etPrecio)
        val btnAgregar = findViewById<MaterialButton>(R.id.btnAgregar)
        val rootView = findViewById<android.view.View>(android.R.id.content)

        cvImagen.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        btnAgregar.setOnClickListener {
            val nombre = etNombre.text.toString().trim()
            val cantidadStr = etCantidad.text.toString().trim()
            val precioStr = etPrecio.text.toString().trim()

            if (nombre.isEmpty() || cantidadStr.isEmpty() || precioStr.isEmpty()) {
                snackbarForzado(rootView, "Completa todos los campos").show()
                return@setOnClickListener
            }

            val cantidad = cantidadStr.toIntOrNull()
            val precio = precioStr.toDoubleOrNull()

            if (cantidad == null || precio == null) {
                snackbarForzado(rootView, "Cantidad y precio deben ser numéricos").show()
                return@setOnClickListener
            }

            val imagenLocal = imagenUri?.let { ImageUtil.copyToInternalStorage(this, it) }

            DataManager.addProducto(
                inventarioId = inventarioId,
                nombre = nombre,
                cantidad = cantidad,
                precio = precio,
                imagenUri = imagenLocal
            )

            setResult(RESULT_OK)
            finish()
        }
    }
}
