package com.example.aliviomobile

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.aliviomobile.network.RetrofitClient
import com.example.aliviomobile.network.models.RecetaResponse
import kotlinx.coroutines.launch

class RecetasActivity : AppCompatActivity() {

    private lateinit var containerRecetas: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_recetas)

        containerRecetas = findViewById(R.id.containerRecetas)
        val token = getSharedPreferences("AlivioPrefs", MODE_PRIVATE).getString("JWT_TOKEN", "") ?: ""

        if (token.isNotEmpty()) {
            cargarListaRecetas("Bearer $token")
        }
    }

    private fun cargarListaRecetas(token: String) {
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.instance.getMisRecetas(token)
                if (response.isSuccessful && response.body() != null) {
                    mostrarRecetasEnPantalla(response.body()!!)
                }
            } catch (_: Exception) { }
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
                val intent = Intent(this, QRRetiroActivity::class.java).apply {
                    putExtra("RECETA_ID", receta.id ?: -1)
                }
                startActivity(intent)
            }

            itemView.setOnClickListener {
                val intent = Intent(this, DetalleRecetaActivity::class.java).apply {
                    putExtra("RECETA_ID", receta.id ?: -1)
                }
                startActivity(intent)
            }

            containerRecetas.addView(itemView)
        }
    }
}