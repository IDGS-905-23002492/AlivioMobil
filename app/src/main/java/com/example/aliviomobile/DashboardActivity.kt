package com.example.aliviomobile

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.aliviomobile.network.RetrofitClient
import com.example.aliviomobile.utils.SessionManager
import com.google.android.material.bottomnavigation.BottomNavigationView
import kotlinx.coroutines.launch

class DashboardActivity : AppCompatActivity() {

    private lateinit var sessionManager: SessionManager
    private lateinit var bottomNav: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        sessionManager = SessionManager(this)
        bottomNav = findViewById(R.id.bottomNavigation)

        if (savedInstanceState == null) {
            cambiarPantalla(InicioFragment())
        }

        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_inicio -> cambiarPantalla(InicioFragment())
                R.id.nav_recetas -> cambiarPantalla(RecetasFragment())
                R.id.nav_kioscos -> cambiarPantalla(KioscosFragment())
                R.id.nav_avisos -> {
                    cambiarPantalla(AvisosFragment())
                    quitarBadgeAvisos() // Al entrar a Avisos quitamos el indicador
                }
                R.id.nav_perfil -> cambiarPantalla(PerfilFragment())
            }
            true
        }

        verificarNotificacionesSinLeer()
    }

    private fun cambiarPantalla(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }

    // Consulta en segundo plano si hay notificaciones sin leer para mostrar el badge rojo
    fun verificarNotificacionesSinLeer() {
        lifecycleScope.launch {
            try {
                val token = sessionManager.getBearerToken()
                val resp = RetrofitClient.instance.getNotificaciones(token)
                if (resp.isSuccessful && resp.body() != null) {
                    val sinLeer = resp.body()!!.count { !it.leida }
                    if (sinLeer > 0) {
                        val badge = bottomNav.getOrCreateBadge(R.id.nav_avisos)
                        badge.isVisible = true
                        badge.number = sinLeer
                        badge.backgroundColor = android.graphics.Color.parseColor("#EF4444") // Rojo
                    } else {
                        quitarBadgeAvisos()
                    }
                }
            } catch (_: Exception) { }
        }
    }

    private fun quitarBadgeAvisos() {
        val badge = bottomNav.getBadge(R.id.nav_avisos)
        if (badge != null) {
            badge.isVisible = false
            badge.clearNumber()
        }
    }
}