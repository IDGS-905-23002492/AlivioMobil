package com.example.aliviomobile

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.card.MaterialCardView

class InicioFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val vista = inflater.inflate(R.layout.fragment_inicio, container, false)

        val cardAlerta = vista.findViewById<MaterialCardView>(R.id.cardRecetaAlertaHome)
        val btnAccesoRecetas = vista.findViewById<LinearLayout>(R.id.btnAccesoRecetas)
        val btnAccesoKioscos = vista.findViewById<LinearLayout>(R.id.btnAccesoKioscos)
        val btnAccesoAvisos = vista.findViewById<LinearLayout>(R.id.btnAccesoAvisos)
        val btnAccesoQR = vista.findViewById<LinearLayout>(R.id.btnAccesoQR)

        // Al pulsar la tarjeta de alerta verde, cambiamos de pestaña a Recetas
        cardAlerta.setOnClickListener {
            irAPestaña(R.id.nav_recetas)
        }

        // Acceso rápido: Recetas
        btnAccesoRecetas.setOnClickListener {
            irAPestaña(R.id.nav_recetas)
        }

        // Acceso rápido: Kioscos
        btnAccesoKioscos.setOnClickListener {
            irAPestaña(R.id.nav_kioscos)
        }

        // Acceso rápido: Avisos
        btnAccesoAvisos.setOnClickListener {
            irAPestaña(R.id.nav_avisos)
        }

        // Acceso rápido: Código QR (Abre de forma directa la actividad del QR dinámico)
        btnAccesoQR.setOnClickListener {
            val intent = Intent(activity, QRRetiroActivity::class.java)
            startActivity(intent)
        }

        return vista
    }

    // Helper interno para mover el BottomNavigationView de la DashboardActivity
    private fun irAPestaña(menuItemId: Int) {
        val nav = activity?.findViewById<BottomNavigationView>(R.id.bottomNavigation)
        nav?.selectedItemId = menuItemId
    }
}