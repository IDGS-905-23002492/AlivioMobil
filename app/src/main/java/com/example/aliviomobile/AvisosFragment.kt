package com.example.aliviomobile

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.aliviomobile.network.RetrofitClient
import com.example.aliviomobile.network.models.NotificacionDto
import com.example.aliviomobile.utils.SessionManager
import com.google.android.material.card.MaterialCardView
import kotlinx.coroutines.launch

class AvisosFragment : Fragment() {

    private lateinit var sessionManager: SessionManager

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val vista = inflater.inflate(R.layout.fragment_avisos, container, false)
        sessionManager = SessionManager(requireContext())

        val tvSinLeer       = vista.findViewById<TextView>(R.id.tvSinLeer)
        val tvMarcarLeidas  = vista.findViewById<TextView>(R.id.tvMarcarLeidas)
        val layoutLoading   = vista.findViewById<LinearLayout>(R.id.layoutLoadingAvisos)
        val layoutEmpty     = vista.findViewById<LinearLayout>(R.id.layoutEmptyAvisos)
        val scrollAvisos    = vista.findViewById<ScrollView>(R.id.scrollAvisos)
        val containerAvisos = vista.findViewById<LinearLayout>(R.id.containerAvisos)
        val imgPill         = vista.findViewById<ImageView>(R.id.imgPillAvisos)

        imgPill.startAnimation(
            AnimationUtils.loadAnimation(requireContext(), R.anim.anim_pill_rotate)
        )

        // ── Cargar notificaciones ──
        cargarNotificaciones(tvSinLeer, layoutLoading, layoutEmpty,
            scrollAvisos, containerAvisos, imgPill, inflater)

        // ── Marcar todas como leídas ──
        tvMarcarLeidas.setOnClickListener {
            marcarTodasLeidas(tvSinLeer, containerAvisos)
        }

        return vista
    }

    private fun cargarNotificaciones(
        tvSinLeer: TextView,
        layoutLoading: LinearLayout,
        layoutEmpty: LinearLayout,
        scroll: ScrollView,
        container: LinearLayout,
        imgPill: ImageView,
        inflater: LayoutInflater
    ) {
        lifecycleScope.launch {
            try {
                val token = sessionManager.getBearerToken()
                val resp  = RetrofitClient.instance.getNotificaciones(token)

                imgPill.clearAnimation()
                layoutLoading.visibility = View.GONE

                if (resp.isSuccessful) {
                    val notifs = resp.body() ?: emptyList()

                    if (notifs.isEmpty()) {
                        layoutEmpty.visibility = View.VISIBLE
                        tvSinLeer.text = ""
                    } else {
                        val sinLeer = notifs.count { !it.leida }
                        tvSinLeer.text = if (sinLeer > 0) "$sinLeer sin leer" else "Todas leídas"
                        scroll.visibility = View.VISIBLE
                        mostrarNotificaciones(notifs, container, inflater, token)
                    }
                } else {
                    layoutEmpty.visibility = View.VISIBLE
                    tvSinLeer.text = ""
                }

            } catch (e: Exception) {
                imgPill.clearAnimation()
                layoutLoading.visibility = View.GONE
                layoutEmpty.visibility   = View.VISIBLE
            }
        }
    }

    private fun mostrarNotificaciones(
        notifs: List<NotificacionDto>,
        container: LinearLayout,
        inflater: LayoutInflater,
        token: String
    ) {
        container.removeAllViews()

        notifs.forEach { notif ->
            // Crear card dinámicamente
            val cardView = MaterialCardView(requireContext()).apply {
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).also { it.bottomMargin = dpToPx(10) }
                radius = dpToPx(12).toFloat()
                cardElevation = dpToPx(2).toFloat()
                setCardBackgroundColor(
                    if (!notif.leida) Color.WHITE else Color.parseColor("#F9FAFB")
                )
            }

            val row = LinearLayout(requireContext()).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity     = android.view.Gravity.CENTER_VERTICAL
                setPadding(dpToPx(14), dpToPx(14), dpToPx(14), dpToPx(14))
            }

            // Ícono según tipo
            val icono = ImageView(requireContext()).apply {
                layoutParams = LinearLayout.LayoutParams(dpToPx(36), dpToPx(36))
                setImageResource(android.R.drawable.ic_popup_reminder)
                val color = when (notif.tipo?.lowercase()) {
                    "receta", "liberacion" -> Color.parseColor("#10B981")
                    "alerta", "error"      -> Color.parseColor("#EF4444")
                    else                   -> Color.parseColor("#F59E0B")
                }
                setColorFilter(color)
            }

            val textos = LinearLayout(requireContext()).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
                ).also { it.marginStart = dpToPx(12) }
            }

            val tvTitulo = TextView(requireContext()).apply {
                text      = notif.getTituloDisplay()
                textSize  = 13.5f
                setTextColor(Color.parseColor("#0F172A"))
                typeface  = android.graphics.Typeface.DEFAULT_BOLD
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
                setPadding(0, dpToPx(3), 0, 0)
            }

            // Punto azul si no leída
            if (!notif.leida) {
                val punto = View(requireContext()).apply {
                    layoutParams = LinearLayout.LayoutParams(dpToPx(8), dpToPx(8)).also {
                        it.marginStart = dpToPx(8)
                    }
                    background = android.graphics.drawable.GradientDrawable().apply {
                        shape = android.graphics.drawable.GradientDrawable.OVAL
                        setColor(Color.parseColor("#2563EB"))
                    }
                }
                row.addView(icono)
                textos.addView(tvTitulo)
                textos.addView(tvMensaje)
                textos.addView(tvFecha)
                row.addView(textos)
                row.addView(punto)
            } else {
                row.addView(icono)
                textos.addView(tvTitulo)
                textos.addView(tvMensaje)
                textos.addView(tvFecha)
                row.addView(textos)
            }

            cardView.addView(row)

            // Tap → marcar como leída
            cardView.setOnClickListener {
                if (!notif.leida && notif.id != null) {
                    marcarLeida(notif.id, token)
                    cardView.setCardBackgroundColor(Color.parseColor("#F9FAFB"))
                }
            }

            container.addView(cardView)
        }
    }

    private fun marcarLeida(id: Int, token: String) {
        lifecycleScope.launch {
            try {
                RetrofitClient.instance.marcarNotificacionLeida(token, id)
            } catch (_: Exception) { }
        }
    }

    private fun marcarTodasLeidas(tvSinLeer: TextView, container: LinearLayout) {
        lifecycleScope.launch {
            try {
                val token = sessionManager.getBearerToken()
                RetrofitClient.instance.marcarTodasLeidas(token)
                tvSinLeer.text = "Todas leídas"
                // Poner fondo gris a todas las cards
                for (i in 0 until container.childCount) {
                    (container.getChildAt(i) as? MaterialCardView)
                        ?.setCardBackgroundColor(Color.parseColor("#F9FAFB"))
                }
            } catch (_: Exception) { }
        }
    }

    private fun dpToPx(dp: Int): Int =
        (dp * resources.displayMetrics.density).toInt()
}