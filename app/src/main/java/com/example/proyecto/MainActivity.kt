package com.example.proyecto

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        DataManager.init(this)
        setContentView(R.layout.activity_main)

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_navigation)
        val fabNuevaVenta = findViewById<FloatingActionButton>(R.id.fabNuevaVenta)

        if (savedInstanceState == null) {
            cargarFragmento(TiendaFragment())
        }

        fabNuevaVenta.setOnClickListener {
            startActivity(Intent(this, NuevaVentaActivity::class.java))
        }

        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_tienda -> {
                    cargarFragmento(TiendaFragment())
                    true
                }
                R.id.nav_inventario -> {
                    cargarFragmento(InventarioFragment())
                    true
                }
                R.id.nav_usuario -> {
                    cargarFragmento(UsuarioFragment())
                    true
                }
                else -> false
            }
        }
    }

    private fun cargarFragmento(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }

    override fun onResume() {
        super.onResume()
        val currentFrag = supportFragmentManager.findFragmentById(R.id.fragment_container)
        if (currentFrag != null) {
            supportFragmentManager.beginTransaction()
                .detach(currentFrag)
                .attach(currentFrag)
                .commit()
        }
    }
}
