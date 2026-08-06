package com.example.aliviomobile

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.aliviomobile.network.RetrofitClient
import com.example.aliviomobile.network.models.RecetaResponse
import com.example.aliviomobile.utils.SessionManager
import kotlinx.coroutines.launch

class RecetasFragment : Fragment() {

    private lateinit var sessionManager: SessionManager
    private lateinit var containerRecetas: LinearLayout
    private lateinit var tvTotalRecetas: TextView
    private lateinit var layoutLoading: LinearLayout
    private lateinit var layoutEmpty: LinearLayout
    private lateinit var scrollRecetas: ScrollView

    private var listaOriginalRecetas: List<RecetaResponse> = emptyList()

    private lateinit var btnTodas: Button
    private lateinit var btnListas: Button
    private lateinit var btnPendientes: Button
    private lateinit var btnParciales: Button

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val vista = inflater.inflate(R.layout.fragment_recetas, container, false)
        sessionManager = SessionManager(requireContext())

        containerRecetas = vista.findViewById(R.id.containerRecetas)
        tvTotalRecetas = vista.findViewById(R.id.tvTotalRecetas)
        layoutLoading = vista.findViewById(R.id.layoutLoadingRecetas)
        layoutEmpty = vista.findViewById(R.id.layoutEmpty)
        scrollRecetas = vista.findViewById(R.id.scrollRecetas)

        btnTodas = vista.findViewById(R.id.btnFiltroTodas)
        btnListas = vista.findViewById(R.id.btnFiltroListas)
        btnPendientes = vista.findViewById(R.id.btnFiltroPendientes)
        btnParciales = vista.findViewById(R.id.btnFiltroParciales)

        configurarFiltros()

        val token = sessionManager.getBearerToken()
        cargarListaRecetas(token)

        return vista
    }

    private fun cargarListaRecetas(token: String) {
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.instance.getMisRecetas(token)

                if (response.isSuccessful && !response.body().isNullOrEmpty()) {
                    listaOriginalRecetas = response.body()!!

                    layoutLoading.visibility = View.GONE
                    layoutEmpty.visibility = View.GONE
                    scrollRecetas.visibility = View.VISIBLE

                    filtrarRecetas("Todas")
                } else if (response.isSuccessful) {
                    layoutLoading.visibility = View.GONE
                    scrollRecetas.visibility = View.GONE
                    layoutEmpty.visibility = View.VISIBLE
                    tvTotalRecetas.text = "0 recetas encontradas"
                } else {
                    layoutLoading.visibility = View.GONE
                    tvTotalRecetas.text = "Error al cargar"
                    Toast.makeText(context, "Error en el servidor", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                layoutLoading.visibility = View.GONE
                tvTotalRecetas.text = "Error de red"
                Toast.makeText(context, "Error de red: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun configurarFiltros() {
        btnTodas.setOnClickListener {
            marcarBotonActivo(btnTodas)
            filtrarRecetas("Todas")
        }
        btnListas.setOnClickListener {
            marcarBotonActivo(btnListas)
            filtrarRecetas("Listas")
        }
        btnPendientes.setOnClickListener {
            marcarBotonActivo(btnPendientes)
            filtrarRecetas("Pendientes")
        }
        btnParciales.setOnClickListener {
            marcarBotonActivo(btnParciales)
            filtrarRecetas("Parciales")
        }
    }

    private fun marcarBotonActivo(btnActivo: Button) {
        val listaBotones = listOf(btnTodas, btnListas, btnPendientes, btnParciales)
        val colorAzul = ContextCompat.getColor(requireContext(), R.color.alivio_blue_primary)
        val colorGrisFondo = Color.parseColor("#F3F4F6")
        val colorTextoOscuro = ContextCompat.getColor(requireContext(), R.color.text_dark)
        val colorBlanco = ContextCompat.getColor(requireContext(), R.color.alivio_white)

        for (btn in listaBotones) {
            if (btn == btnActivo) {
                btn.backgroundTintList = android.content.res.ColorStateList.valueOf(colorAzul)
                btn.setTextColor(colorBlanco)
            } else {
                btn.backgroundTintList = android.content.res.ColorStateList.valueOf(colorGrisFondo)
                btn.setTextColor(colorTextoOscuro)
            }
        }
    }

    private fun filtrarRecetas(criterio: String) {
        val filtradas = when (criterio) {
            "Listas" -> listaOriginalRecetas.filter { it.getEstatusDisplay().contains("Lista", ignoreCase = true) || it.getEstatusDisplay().contains("Completada", ignoreCase = true) }
            "Pendientes" -> listaOriginalRecetas.filter { it.getEstatusDisplay().contains("Activa", ignoreCase = true) || it.getEstatusDisplay().contains("Pendiente", ignoreCase = true) }
            "Parciales" -> listaOriginalRecetas.filter { it.getEstatusDisplay().contains("Parcial", ignoreCase = true) }
            else -> listaOriginalRecetas
        }

        // Actualizar texto del header azul
        tvTotalRecetas.text = "${filtradas.size} receta(s) disponible(s)"

        if (filtradas.isEmpty()) {
            scrollRecetas.visibility = View.GONE
            layoutEmpty.visibility = View.VISIBLE
        } else {
            layoutEmpty.visibility = View.GONE
            scrollRecetas.visibility = View.VISIBLE
            mostrarRecetasEnPantalla(filtradas)
        }
    }

    private fun mostrarRecetasEnPantalla(recetas: List<RecetaResponse>) {
        containerRecetas.removeAllViews()

        for (receta in recetas) {
            val itemView = layoutInflater.inflate(R.layout.item_receta, containerRecetas, false)

            itemView.findViewById<TextView>(R.id.tvItemFolio).text = receta.getFolioDisplay()
            itemView.findViewById<TextView>(R.id.tvItemFecha).text = "Vence: ${receta.getFechaExpDisplay()}"
            itemView.findViewById<TextView>(R.id.tvItemMedico).text = receta.getMedicoDisplay()
            itemView.findViewById<TextView>(R.id.tvItemMedicamentos).text = receta.nombrePaciente ?: ""
            itemView.findViewById<TextView>(R.id.tvItemEstatus).text = receta.getEstatusDisplay()

            val btnQR = itemView.findViewById<Button>(R.id.btnItemVerQR)
            btnQR.visibility = View.VISIBLE

            btnQR.setOnClickListener {
                val intent = Intent(requireContext(), QRRetiroActivity::class.java).apply {
                    putExtra("RECETA_ID", receta.id ?: -1)
                }
                startActivity(intent)
            }

            itemView.setOnClickListener {
                val intent = Intent(requireContext(), DetalleRecetaActivity::class.java).apply {
                    putExtra("RECETA_ID", receta.id ?: -1)
                }
                startActivity(intent)
            }

            containerRecetas.addView(itemView)
        }
    }
}