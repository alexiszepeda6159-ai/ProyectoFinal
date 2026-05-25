package com.example.proyecto

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText

class LoginActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val etUsuario = findViewById<TextInputEditText>(R.id.etUsuario)
        val etContrasena = findViewById<TextInputEditText>(R.id.etContrasena)
        val btnLogin = findViewById<MaterialButton>(R.id.btnLogin)
        val tvCrearCuenta = findViewById<android.widget.TextView>(R.id.tvCrearCuenta)

        DataManager.init(this)

        btnLogin.setOnClickListener {
            val usuario = etUsuario.text.toString().trim()
            val contrasena = etContrasena.text.toString().trim()

            if (usuario.isEmpty() || contrasena.isEmpty()) {
                Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val prefs = getSharedPreferences("usuarios", Context.MODE_PRIVATE)
            val storedPassword = prefs.getString("pass_$usuario", null)

            if (storedPassword == null) {
                Toast.makeText(this, "El usuario no existe", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (storedPassword != contrasena) {
                Toast.makeText(this, "Contraseña incorrecta", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            prefs.edit().putString("session_usuario", usuario).apply()

            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }

        tvCrearCuenta.setOnClickListener {
            startActivity(Intent(this, RegistroActivity::class.java))
        }
    }
}
