package com.example.aliviomobile

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView

class DashboardActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNavigation)

        // Cargar por defecto la pestaña de Inicio al arrancar
        if (savedInstanceState == null) {
            cambiarPantalla(InicioFragment())
        }

        // Manejador de clics del menú de 5 botones
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_inicio -> cambiarPantalla(InicioFragment())
                R.id.nav_recetas -> cambiarPantalla(RecetasFragment())
                R.id.nav_kioscos -> cambiarPantalla(KioscosFragment())
                R.id.nav_avisos -> cambiarPantalla(AvisosFragment())
                R.id.nav_perfil -> cambiarPantalla(PerfilFragment())
            }
            true
        }
    }

    // Método maestro para inyectar fragmentos de forma fluida
    private fun cambiarPantalla(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }
}