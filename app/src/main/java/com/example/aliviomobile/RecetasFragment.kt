package com.example.aliviomobile

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.aliviomobile.network.RetrofitClient
import com.example.aliviomobile.network.models.RecetaResponse
import com.example.aliviomobile.utils.SessionManager
import kotlinx.coroutines.launch

class RecetasFragment : Fragment() {

    private lateinit var sessionManager: SessionManager
    private var todasLasRecetas: List<RecetaResponse> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val vista = inflater.inflate(R.layout.fragment_recetas, container, false)
        sessionManager = SessionManager(requireContext())

        val tvTotal          = vista.findViewById<TextView>(R.id.tvTotalRecetas)
        val layoutLoading    = vista.findViewById<LinearLayout>(R.id.layoutLoadingRecetas)
        val layoutEmpty      = vista.findViewById<LinearLayout>(R.id.layoutEmpty)
        val scrollRecetas    = vista.findViewById<ScrollView>(R.id.scrollRecetas)
        val containerRecetas = vista.findViewById<LinearLayout>(R.id.containerRecetas)
        val imgPill          = vista.findViewById<ImageView>(R.id.imgPillRecetas)
        val btnTodas         = vista.findViewById<Button>(R.id.btnFiltroTodas)
        val btnListas        = vista.findViewById<Button>(R.id.btnFiltroListas)
        val btnPendientes    = vista.findViewById<Button>(R.id.btnFiltroPendientes)
        val btnParciales     = vista.findViewById<Button>(R.id.btnFiltroParciales)

        imgPill.startAnimation(
            AnimationUtils.loadAnimation(requireContext(), R.anim.anim_pill_rotate)
        )

        btnTodas.setOnClickListener {
            setFiltroActivo(btnTodas, btnListas, btnPendientes, btnParciales)
            mostrarRecetas(todasLasRecetas, containerRecetas, scrollRecetas, layoutEmpty, inflater)
        }
        btnListas.setOnClickListener {
            setFiltroActivo(btnListas, btnTodas, btnPendientes, btnParciales)
            mostrarRecetas(todasLasRecetas.filter { it.isListaParaRecoger() },
                containerRecetas, scrollRecetas, layoutEmpty, inflater)
        }
        btnPendientes.setOnClickListener {
            setFiltroActivo(btnPendientes, btnTodas, btnListas, btnParciales)
            mostrarRecetas(todasLasRecetas.filter { it.isPendiente() },
                containerRecetas, scrollRecetas, layoutEmpty, inflater)
        }
        btnParciales.setOnClickListener {
            setFiltroActivo(btnParciales, btnTodas, btnListas, btnPendientes)
            mostrarRecetas(todasLasRecetas.filter { it.isParcial() },
                containerRecetas, scrollRecetas, layoutEmpty, inflater)
        }

        cargarRecetas(tvTotal, layoutLoading, layoutEmpty, scrollRecetas,
            containerRecetas, imgPill, inflater)

        return vista
    }

    private fun cargarRecetas(
        tvTotal: TextView,
        layoutLoading: LinearLayout,
        layoutEmpty: LinearLayout,
        scrollRecetas: ScrollView,
        containerRecetas: LinearLayout,
        imgPill: ImageView,
        inflater: LayoutInflater
    ) {
        lifecycleScope.launch {
            try {
                val token = sessionManager.getBearerToken()
                val resp  = RetrofitClient.instance.getMisRecetas(token)

                Log.d("RECETAS", "HTTP ${resp.code()} — body: ${resp.body()?.size} items")

                imgPill.clearAnimation()
                layoutLoading.visibility = View.GONE

                if (resp.isSuccessful) {
                    val recetas = resp.body() ?: emptyList()

                    if (recetas.isEmpty()) {
                        layoutEmpty.visibility = View.VISIBLE
                        tvTotal.text = "Sin recetas"
                    } else {
                        todasLasRecetas = recetas
                        val n = recetas.size
                        tvTotal.text = "$n receta${if (n != 1) "s" else ""} vigente${if (n != 1) "s" else ""}"
                        mostrarRecetas(recetas, containerRecetas, scrollRecetas, layoutEmpty, inflater)
                    }
                } else {
                    Log.e("RECETAS", "Error ${resp.code()}: ${resp.errorBody()?.string()}")
                    layoutEmpty.visibility = View.VISIBLE
                    tvTotal.text = "Error al cargar"
                }

            } catch (e: Exception) {
                Log.e("RECETAS", "Excepción: ${e.message}", e)
                imgPill.clearAnimation()
                layoutLoading.visibility = View.GONE
                layoutEmpty.visibility   = View.VISIBLE
                tvTotal.text = "Sin conexión"
            }
        }
    }

    private fun mostrarRecetas(
        recetas: List<RecetaResponse>,
        container: LinearLayout,
        scroll: ScrollView,
        layoutEmpty: LinearLayout,
        inflater: LayoutInflater
    ) {
        container.removeAllViews()

        if (recetas.isEmpty()) {
            scroll.visibility      = View.GONE
            layoutEmpty.visibility = View.VISIBLE
            return
        }

        scroll.visibility      = View.VISIBLE
        layoutEmpty.visibility = View.GONE

        recetas.forEach { receta ->
            val itemView  = inflater.inflate(R.layout.item_receta, container, false)

            val tvFolio       = itemView.findViewById<TextView>(R.id.tvItemFolio)
            val tvFecha       = itemView.findViewById<TextView>(R.id.tvItemFecha)
            val tvMedico      = itemView.findViewById<TextView>(R.id.tvItemMedico)
            val tvMeds        = itemView.findViewById<TextView>(R.id.tvItemMedicamentos)
            val tvEstatus     = itemView.findViewById<TextView>(R.id.tvItemEstatus)
            val btnVerQR      = itemView.findViewById<Button>(R.id.btnItemVerQR)
            val viewStatusBar = itemView.findViewById<View>(R.id.viewStatusBar)

            tvFolio.text  = receta.getFolioDisplay()
            tvFecha.text  = "Vence: ${receta.getFechaExpDisplay()}"
            tvMedico.text = receta.getMedicoDisplay()
            tvMeds.text   = receta.nombrePaciente ?: ""
            tvEstatus.text = receta.getEstatusDisplay()

            when {
                receta.isListaParaRecoger() -> {
                    tvEstatus.setTextColor(Color.parseColor("#16A34A"))
                    tvEstatus.setBackgroundResource(R.drawable.bg_status_badge)
                    viewStatusBar.setBackgroundColor(Color.parseColor("#10B981"))
                    btnVerQR.visibility = View.VISIBLE
                }
                receta.isParcial() -> {
                    tvEstatus.setTextColor(Color.parseColor("#D97706"))
                    tvEstatus.background = null
                    viewStatusBar.setBackgroundColor(Color.parseColor("#F59E0B"))
                }
                else -> {
                    tvEstatus.setTextColor(Color.parseColor("#6B7280"))
                    tvEstatus.background = null
                    viewStatusBar.setBackgroundColor(Color.parseColor("#CBD5E1"))
                }
            }

            btnVerQR.setOnClickListener {
                val intent = Intent(activity, QRRetiroActivity::class.java).apply {
                    putExtra("folio",    receta.getFolioDisplay())
                    putExtra("recetaId", receta.id)
                }
                startActivity(intent)
            }

            container.addView(itemView)
        }
    }

    private fun setFiltroActivo(activo: Button, vararg inactivos: Button) {
        activo.backgroundTintList =
            android.content.res.ColorStateList.valueOf(Color.parseColor("#2563EB"))
        activo.setTextColor(Color.WHITE)
        inactivos.forEach {
            it.backgroundTintList =
                android.content.res.ColorStateList.valueOf(Color.parseColor("#F3F4F6"))
            it.setTextColor(Color.parseColor("#374151"))
        }
    }
}