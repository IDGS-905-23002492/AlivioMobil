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
            scrollAvisos, containerAvisos, imgPill)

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
        imgPill: ImageView
    ) {
        lifecycleScope.launch {
            try {
                val token = sessionManager.getBearerToken()
                val resp  = RetrofitClient.instance.getNotificaciones(token)

                imgPill.clearAnimation()
                layoutLoading.visibility = View.GONE

                if (resp.isSuccessful && !resp.body().isNullOrEmpty()) {
                    val notifs = resp.body()!!

                    val sinLeer = notifs.count { !it.leida }
                    tvSinLeer.text = if (sinLeer > 0) "$sinLeer sin leer" else "Todas leídas"

                    layoutEmpty.visibility = View.GONE
                    scroll.visibility = View.VISIBLE
                    mostrarNotificaciones(notifs, container, token, tvSinLeer)
                } else {
                    layoutEmpty.visibility = View.VISIBLE
                    scroll.visibility = View.GONE
                    tvSinLeer.text = ""
                }

            } catch (e: Exception) {
                imgPill.clearAnimation()
                layoutLoading.visibility = View.GONE
                scroll.visibility = View.GONE
                layoutEmpty.visibility   = View.VISIBLE
                tvSinLeer.text = ""
            }
        }
    }

    private fun mostrarNotificaciones(
        notifs: List<NotificacionDto>,
        container: LinearLayout,
        token: String,
        tvSinLeer: TextView
    ) {
        container.removeAllViews()

        // Lista mutable local para llevar el control de estados de lectura
        val listaEstadoLocal = notifs.map { it to it.leida }.toMutableList()

        listaEstadoLocal.forEachIndexed { index, pair ->
            val notif = pair.first
            var estaLeida = pair.second

            val cardView = MaterialCardView(requireContext()).apply {
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).also { it.bottomMargin = dpToPx(10) }
                radius = dpToPx(12).toFloat()
                cardElevation = dpToPx(2).toFloat()
                strokeWidth = 0
                setCardBackgroundColor(
                    if (!estaLeida) Color.WHITE else Color.parseColor("#F8FAFC")
                )
            }

            val row = LinearLayout(requireContext()).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity     = android.view.Gravity.CENTER_VERTICAL
                setPadding(dpToPx(14), dpToPx(14), dpToPx(14), dpToPx(14))
            }

            // Selección de ícono y color por evento
            val tipoNormalizado = notif.tipo?.lowercase() ?: ""
            val (drawableRes, colorHex) = when {
                tipoNormalizado.contains("receta") || tipoNormalizado.contains("asignad") ->
                    Pair(android.R.drawable.ic_menu_agenda, "#2563EB")

                tipoNormalizado.contains("surtid") || tipoNormalizado.contains("entrega") ->
                    Pair(android.R.drawable.checkbox_on_background, "#10B981")

                tipoNormalizado.contains("liberac") || tipoNormalizado.contains("list") ->
                    Pair(android.R.drawable.ic_dialog_map, "#D97706")

                tipoNormalizado.contains("alerta") || tipoNormalizado.contains("venc") ->
                    Pair(android.R.drawable.ic_dialog_alert, "#EF4444")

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

            textos.addView(tvTitulo)
            textos.addView(tvMensaje)
            textos.addView(tvFecha)

            row.addView(icono)
            row.addView(textos)

            // Indicador azul de no leído
            var puntoIndicador: View? = null
            if (!estaLeida) {
                puntoIndicador = View(requireContext()).apply {
                    layoutParams = LinearLayout.LayoutParams(dpToPx(8), dpToPx(8)).also {
                        it.marginStart = dpToPx(8)
                    }
                    background = android.graphics.drawable.GradientDrawable().apply {
                        shape = android.graphics.drawable.GradientDrawable.OVAL
                        setColor(Color.parseColor("#2563EB"))
                    }
                }
                row.addView(puntoIndicador)
            }

            cardView.addView(row)

            // ClickListener corregido sin errores de tipos
            cardView.setOnClickListener {
                if (!estaLeida) {
                    estaLeida = true
                    listaEstadoLocal[index] = Pair(notif, true)

                    notif.id?.let { idNotif ->
                        marcarLeida(idNotif, token)
                    }

                    cardView.setCardBackgroundColor(Color.parseColor("#F8FAFC"))

                    puntoIndicador?.let { p ->
                        row.removeView(p)
                    }

                    val sinLeerRestantes = listaEstadoLocal.count { !it.second }
                    tvSinLeer.text = if (sinLeerRestantes > 0) "$sinLeerRestantes sin leer" else "Todas leídas"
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

                for (i in 0 until container.childCount) {
                    val card = container.getChildAt(i) as? MaterialCardView
                    card?.setCardBackgroundColor(Color.parseColor("#F8FAFC"))

                    val row = card?.getChildAt(0) as? LinearLayout
                    if (row != null && row.childCount > 2) {
                        row.removeViewAt(2)
                    }
                }
            } catch (_: Exception) { }
        }
    }

    private fun dpToPx(dp: Int): Int =
        (dp * resources.displayMetrics.density).toInt()
}