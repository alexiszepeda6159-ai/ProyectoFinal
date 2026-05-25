package com.example.proyecto

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.google.android.material.button.MaterialButton

class UsuarioFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_usuario, container, false)

        val tvUserName = view.findViewById<TextView>(R.id.tvUserName)
        val btnCerrarSesion = view.findViewById<MaterialButton>(R.id.btnCerrarSesion)

        val prefs = requireContext().getSharedPreferences("usuarios", Context.MODE_PRIVATE)
        val username = prefs.getString("session_usuario", "Usuario") ?: "Usuario"
        tvUserName.text = username

        btnCerrarSesion.setOnClickListener {
            prefs.edit().remove("session_usuario").apply()
            val intent = Intent(requireContext(), LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            requireActivity().finish()
        }

        return view
    }
}
