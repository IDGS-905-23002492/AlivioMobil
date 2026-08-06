package com.example.aliviomobile

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.aliviomobile.network.RetrofitClient
import com.example.aliviomobile.network.models.NotificacionDto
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

        // ── Referencias del Layout ──
        val tvSaludo             = vista.findViewById<TextView>(R.id.tvSaludo)
        val tvNombre             = vista.findViewById<TextView>(R.id.tvNombreUsuario)
        val tvContListas         = vista.findViewById<TextView>(R.id.tvContadorListas)
        val tvContPendientes     = vista.findViewById<TextView>(R.id.tvContadorPendientes)
        val tvContParciales      = vista.findViewById<TextView>(R.id.tvContadorParciales)
        val cardAlerta           = vista.findViewById<MaterialCardView>(R.id.cardRecetaAlertaHome)
        val tvResumenAlerta      = vista.findViewById<TextView>(R.id.tvResumenAlerta)
        val btnRecetas           = vista.findViewById<LinearLayout>(R.id.btnAccesoRecetas)
        val btnKioscos           = vista.findViewById<LinearLayout>(R.id.btnAccesoKioscos)
        val btnQR                = vista.findViewById<LinearLayout>(R.id.btnAccesoQR)
        val btnAvisos            = vista.findViewById<LinearLayout>(R.id.btnAccesoAvisos)
        val tvVerTodas           = vista.findViewById<TextView>(R.id.tvVerTodasNotif)
        val btnCampana           = vista.findViewById<ImageView>(R.id.btnCampanaHeader)
        val containerNotifInicio = vista.findViewById<LinearLayout>(R.id.containerNotifInicio)

        val hora = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        tvSaludo.text = when {
            hora in 6..11  -> "Buenos días,"
            hora in 12..18 -> "Buenas tardes,"
            else           -> "Buenas noches,"
        }

        val token = sessionManager.getBearerToken()

        // ── Carga asíncrona de datos desde el backend ──
        lifecycleScope.launch {
            // 1. Cargar datos del perfil del usuario
            try {
                val perfilResp = RetrofitClient.instance.getPerfil(token)
                if (perfilResp.isSuccessful && perfilResp.body() != null) {
                    val perfil = perfilResp.body()!!
                    sessionManager.saveNombreYRol(
                        nombre = perfil.getNombreDisplay(),
                        rol    = perfil.getRolDisplay()
                    )
                    val primerNombre = perfil.getNombreDisplay()
                        .split(" ")
                        .firstOrNull() ?: "Usuario"
                    tvNombre.text = "$primerNombre 👋"
                } else {
                    tvNombre.text = "Usuario 👋"
                }
            } catch (_: Exception) {
                tvNombre.text = "Usuario 👋"
            }

            try {
                val recetasResp = RetrofitClient.instance.getMisRecetas(token)
                if (recetasResp.isSuccessful && recetasResp.body() != null) {
                    val recetas = recetasResp.body()!!

                    // Estatus del Enum C#: Activa, Surtida, Expirada, Cancelada
                    val listas = recetas.count {
                        val e = it.getEstatusDisplay().uppercase()
                        e.contains("ACTIVA") || e.contains("LISTA") || e.contains("COMPLETADA") || e.contains("READY")
                    }

                    val pendientes = recetas.count {
                        val e = it.getEstatusDisplay().uppercase()
                        e.contains("PENDIENTE") || e.contains("PENDING")
                    }

                    val parciales = recetas.count {
                        val e = it.getEstatusDisplay().uppercase()
                        e.contains("PARCIAL") || e.contains("ENTREGADA")
                    }

                    tvContListas.text     = listas.toString()
                    tvContPendientes.text = pendientes.toString()
                    tvContParciales.text  = parciales.toString()

                    if (listas > 0) {
                        tvResumenAlerta.text = "$listas receta${if (listas > 1) "s" else ""} lista${if (listas > 1) "s" else ""} para recoger"
                        cardAlerta.visibility = View.VISIBLE
                    } else {
                        cardAlerta.visibility = View.GONE
                    }
                } else {
                    mostrarContadoresVacios(tvContListas, tvContPendientes, tvContParciales, cardAlerta)
                }
            } catch (_: Exception) {
                mostrarContadoresVacios(tvContListas, tvContPendientes, tvContParciales, cardAlerta)
            }

            // 3. Cargar notificaciones dinámicas reales desde la API
            try {
                val notifResp = RetrofitClient.instance.getNotificaciones(token)
                if (notifResp.isSuccessful && !notifResp.body().isNullOrEmpty()) {
                    val ultimas = notifResp.body()!!.take(2)
                    mostrarNotificacionesRecientes(ultimas, containerNotifInicio)
                } else {
                    mostrarEstadoSinNotificaciones(containerNotifInicio)
                }
            } catch (_: Exception) {
                mostrarEstadoSinNotificaciones(containerNotifInicio)
            }
        }

        // ── Navegación y Eventos de Clic ──
        cardAlerta.setOnClickListener  { irAPestana(R.id.nav_recetas) }
        btnRecetas.setOnClickListener  { irAPestana(R.id.nav_recetas) }
        btnKioscos.setOnClickListener  { irAPestana(R.id.nav_kioscos) }
        btnAvisos.setOnClickListener   { irAPestana(R.id.nav_avisos)  }
        tvVerTodas.setOnClickListener  { irAPestana(R.id.nav_avisos)  }
        btnCampana.setOnClickListener  { irAPestana(R.id.nav_avisos)  }

        btnQR.setOnClickListener {
            startActivity(Intent(activity, QRRetiroActivity::class.java))
        }

        return vista
    }

    // ── Construcción dinámica de las notificaciones en pantalla ──
    private fun mostrarNotificacionesRecientes(
        notifs: List<NotificacionDto>,
        container: LinearLayout
    ) {
        container.removeAllViews()

        notifs.forEach { notif ->
            val cardView = MaterialCardView(requireContext()).apply {
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).also { it.bottomMargin = dpToPx(8) }
                radius = dpToPx(12).toFloat()
                cardElevation = dpToPx(2).toFloat()
                strokeWidth = 0
                setCardBackgroundColor(Color.WHITE)
            }

            val row = LinearLayout(requireContext()).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity     = Gravity.CENTER_VERTICAL
                setPadding(dpToPx(14), dpToPx(14), dpToPx(14), dpToPx(14))
            }

            val tipoNormalizado = notif.tipo?.lowercase() ?: ""
            val (drawableRes, colorHex) = when {
                tipoNormalizado.contains("receta") || tipoNormalizado.contains("asignad") ->
                    Pair(android.R.drawable.ic_menu_agenda, "#2563EB")
                tipoNormalizado.contains("surtid") || tipoNormalizado.contains("entrega") ->
                    Pair(android.R.drawable.checkbox_on_background, "#10B981")
                tipoNormalizado.contains("liberac") || tipoNormalizado.contains("list") ->
                    Pair(android.R.drawable.ic_dialog_map, "#D97706")
                else ->
                    Pair(android.R.drawable.ic_popup_reminder, "#6B7280")
            }

            val icono = ImageView(requireContext()).apply {
                layoutParams = LinearLayout.LayoutParams(dpToPx(32), dpToPx(32))
                setImageResource(drawableRes)
                setColorFilter(Color.parseColor(colorHex))
            }

            val textos = LinearLayout(requireContext()).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
                ).also { it.marginStart = dpToPx(12) }
            }

            val tvTitulo = TextView(requireContext()).apply {
                text      = notif.getTituloDisplay()
                textSize  = 13f
                setTextColor(Color.parseColor("#0F172A"))
                typeface  = Typeface.DEFAULT_BOLD
            }

            val tvMensaje = TextView(requireContext()).apply {
                text      = notif.getMensajeDisplay()
                textSize  = 12f
                setTextColor(Color.parseColor("#64748B"))
                setPadding(0, dpToPx(2), 0, 0)
            }

            val tvFecha = TextView(requireContext()).apply {
                text      = notif.getFechaDisplay()
                textSize  = 11f
                setTextColor(Color.parseColor("#94A3B8"))
                setPadding(0, dpToPx(2), 0, 0)
            }

            textos.addView(tvTitulo)
            textos.addView(tvMensaje)
            textos.addView(tvFecha)

            row.addView(icono)
            row.addView(textos)
            cardView.addView(row)

            cardView.setOnClickListener {
                irAPestana(R.id.nav_avisos)
            }

            container.addView(cardView)
        }
    }

    private fun mostrarEstadoSinNotificaciones(container: LinearLayout) {
        container.removeAllViews()
        val tvVacio = TextView(requireContext()).apply {
            text = "Sin notificaciones recientes"
            textSize = 13f
            setTextColor(Color.parseColor("#94A3B8"))
            setPadding(0, dpToPx(8), 0, dpToPx(8))
        }
        container.addView(tvVacio)
    }

    private fun mostrarContadoresVacios(
        c1: TextView, c2: TextView, c3: TextView, card: MaterialCardView
    ) {
        c1.text = "0"
        c2.text = "0"
        c3.text = "0"
        card.visibility = View.GONE
    }

    private fun irAPestana(menuItemId: Int) {
        val nav = activity?.findViewById<BottomNavigationView>(R.id.bottomNavigation)
        nav?.selectedItemId = menuItemId
    }

    private fun dpToPx(dp: Int): Int =
        (dp * resources.displayMetrics.density).toInt()
}