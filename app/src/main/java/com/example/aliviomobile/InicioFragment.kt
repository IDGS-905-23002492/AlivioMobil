package com.example.aliviomobile

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.aliviomobile.network.RetrofitClient
import com.example.aliviomobile.utils.SessionManager
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.card.MaterialCardView
import kotlinx.coroutines.launch
import java.util.Calendar

class InicioFragment : Fragment() {

    private lateinit var sessionManager: SessionManager

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val vista = inflater.inflate(R.layout.fragment_inicio, container, false)
        sessionManager = SessionManager(requireContext())

        // ── Referencias ──
        val tvSaludo         = vista.findViewById<TextView>(R.id.tvSaludo)
        val tvNombre         = vista.findViewById<TextView>(R.id.tvNombreUsuario)
        val tvContListas     = vista.findViewById<TextView>(R.id.tvContadorListas)
        val tvContPendientes = vista.findViewById<TextView>(R.id.tvContadorPendientes)
        val tvContParciales  = vista.findViewById<TextView>(R.id.tvContadorParciales)
        val cardAlerta       = vista.findViewById<MaterialCardView>(R.id.cardRecetaAlertaHome)
        val tvResumenAlerta  = vista.findViewById<TextView>(R.id.tvResumenAlerta)
        val btnRecetas       = vista.findViewById<LinearLayout>(R.id.btnAccesoRecetas)
        val btnKioscos       = vista.findViewById<LinearLayout>(R.id.btnAccesoKioscos)
        val btnQR            = vista.findViewById<LinearLayout>(R.id.btnAccesoQR)
        val btnAvisos        = vista.findViewById<LinearLayout>(R.id.btnAccesoAvisos)

        // ── Saludo según la hora ──
        val hora = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        tvSaludo.text = when {
            hora in 6..11  -> "Buenos días,"
            hora in 12..18 -> "Buenas tardes,"
            else           -> "Buenas noches,"
        }

        // ── Cargar perfil desde GET /api/Auth/me ──
        val token = sessionManager.getBearerToken()

        lifecycleScope.launch {
            try {
                val perfilResp = RetrofitClient.instance.getPerfil(token)

                if (perfilResp.isSuccessful) {
                    val perfil = perfilResp.body()

                    if (perfil != null) {
                        // Guardar nombre y rol en sesión para usarlos en otras pantallas
                        sessionManager.saveNombreYRol(
                            nombre = perfil.getNombreDisplay(),
                            rol    = perfil.getRolDisplay()
                        )

                        // Mostrar primer nombre + emoji
                        val primerNombre = perfil.getNombreDisplay()
                            .split(" ")
                            .firstOrNull() ?: "Usuario"
                        tvNombre.text = "$primerNombre 👋"

                    } else {
                        tvNombre.text = "Usuario 👋"
                    }
                } else {
                    tvNombre.text = "Usuario 👋"
                }

            } catch (e: Exception) {
                tvNombre.text = "Usuario 👋"
            }

            // ── Cargar recetas (cuando tengas el endpoint correcto) ──
            try {
                val recetasResp = RetrofitClient.instance.getMisRecetas(token)

                if (recetasResp.isSuccessful) {
                    val recetas = recetasResp.body() ?: emptyList()

                    val listas = recetas.count { r ->
                        val s = (r.estatus ?: r.estado ?: "").lowercase()
                        s.contains("lista") || s.contains("liberada") || s.contains("disponible")
                    }
                    val pendientes = recetas.count { r ->
                        val s = (r.estatus ?: r.estado ?: "").lowercase()
                        s.contains("pendiente")
                    }
                    val parciales = recetas.count { r ->
                        val s = (r.estatus ?: r.estado ?: "").lowercase()
                        s.contains("parcial")
                    }

                    tvContListas.text     = listas.toString()
                    tvContPendientes.text = pendientes.toString()
                    tvContParciales.text  = parciales.toString()

                    // Actualizar tarjeta de alerta
                    if (listas > 0) {
                        tvResumenAlerta.text =
                            "$listas receta${if (listas > 1) "s" else ""} lista${if (listas > 1) "s" else ""} para recoger"
                        cardAlerta.visibility = View.VISIBLE
                    } else {
                        cardAlerta.visibility = View.GONE
                    }

                } else {
                    // El endpoint aún no está correcto — mantener estado de carga
                    tvContListas.text     = "–"
                    tvContPendientes.text = "–"
                    tvContParciales.text  = "–"
                }

            } catch (e: Exception) {
                tvContListas.text     = "–"
                tvContPendientes.text = "–"
                tvContParciales.text  = "–"
            }
        }

        // ── Navegación ──
        cardAlerta.setOnClickListener  { irAPestana(R.id.nav_recetas) }
        btnRecetas.setOnClickListener  { irAPestana(R.id.nav_recetas) }
        btnKioscos.setOnClickListener  { irAPestana(R.id.nav_kioscos) }
        btnAvisos.setOnClickListener   { irAPestana(R.id.nav_avisos)  }
        btnQR.setOnClickListener {
            startActivity(Intent(activity, QRRetiroActivity::class.java))
        }

        return vista
    }

    private fun irAPestana(menuItemId: Int) {
        val nav = activity?.findViewById<BottomNavigationView>(R.id.bottomNavigation)
        nav?.selectedItemId = menuItemId
    }
}