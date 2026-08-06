package com.example.aliviomobile

import android.annotation.SuppressLint
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.preference.PreferenceManager
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.LinearLayout
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.aliviomobile.data.KioskoPublicoDto
import com.example.aliviomobile.network.RetrofitClient
import com.google.android.material.bottomnavigation.BottomNavigationView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.XYTileSource
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

class KioscosFragment : Fragment() {

    private lateinit var map: MapView
    private lateinit var rvKioscos: RecyclerView

    private val CARTO_TILES = XYTileSource(
        "CartoDB-Positron",
        0, 19, 256, ".png",
        arrayOf(
            "https://a.basemaps.cartocdn.com/light_all/",
            "https://b.basemaps.cartocdn.com/light_all/",
            "https://c.basemaps.cartocdn.com/light_all/"
        )
    )

    @SuppressLint("ClickableViewAccessibility")
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val ctx = requireActivity().applicationContext

        Configuration.getInstance().userAgentValue = "AlivioMobileApp/1.0 (" + ctx.packageName + ")"
        Configuration.getInstance().load(ctx, PreferenceManager.getDefaultSharedPreferences(ctx))

        val vista = inflater.inflate(R.layout.fragment_kioscos, container, false)

        val btnVolver = vista.findViewById<LinearLayout>(R.id.btnVolverKioscos)
        btnVolver.setOnClickListener {
            val nav = activity?.findViewById<BottomNavigationView>(R.id.bottomNavigation)
            nav?.selectedItemId = R.id.nav_inicio
        }

        // Configurar RecyclerView
        rvKioscos = vista.findViewById(R.id.rvKioscos)
        rvKioscos.layoutManager = LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false)

        // Configurar Mapa
        map = vista.findViewById(R.id.mapaKioscos)
        map.setTileSource(CARTO_TILES)
        map.setMultiTouchControls(true)

        map.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
                    map.parent.requestDisallowInterceptTouchEvent(true)
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    map.parent.requestDisallowInterceptTouchEvent(false)
                }
            }
            false
        }

        val centroInicial = GeoPoint(21.1226, -101.6807)
        map.controller.setZoom(13.5)
        map.controller.setCenter(centroInicial)

        cargarKioskos()

        return vista
    }

    private fun cargarKioskos() {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val response = RetrofitClient.instance.getKioskosPublicos()

                if (response.isSuccessful && response.body() != null) {
                    val kioskos = response.body()!!

                    withContext(Dispatchers.Main) {
                        map.overlays.clear()

                        if (kioskos.isNotEmpty()) {
                            rvKioscos.visibility = View.VISIBLE

                            // Configurar Adapter
                            rvKioscos.adapter = KioscosAdapter(kioskos) { kioskoSeleccionado ->
                                centrarEnMapa(kioskoSeleccionado.latitud, kioskoSeleccionado.longitud)
                            }

                            // Dibujar marcadores en el mapa
                            for ((index, k) in kioskos.withIndex()) {
                                if (k.latitud != null && k.longitud != null) {
                                    agregarMarcadorCircular(k, index)
                                }
                            }
                        } else {
                            rvKioscos.visibility = View.GONE
                        }

                        map.invalidate()
                    }
                } else {
                    withContext(Dispatchers.Main) {
                        rvKioscos.visibility = View.GONE
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    rvKioscos.visibility = View.GONE
                }
            }
        }
    }

    private fun agregarMarcadorCircular(kiosko: KioskoPublicoDto, posicionEnLista: Int) {
        val punto = GeoPoint(kiosko.latitud!!, kiosko.longitud!!)
        val marker = Marker(map)

        marker.position = punto
        marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)

        val colorHex = if (kiosko.conectado) 0xFF4CAF50.toInt() else 0xFFF44336.toInt()
        val circleDrawable = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(colorHex)
            setStroke(5, 0xFFFFFFFF.toInt())
            setSize(48, 48)
        }
        marker.icon = circleDrawable

        marker.setOnMarkerClickListener { _, _ ->
            centrarEnMapa(kiosko.latitud, kiosko.longitud)
            true
        }

        map.overlays.add(marker)
    }

    private fun centrarEnMapa(lat: Double?, lon: Double?) {
        if (lat != null && lon != null) {
            val punto = GeoPoint(lat, lon)
            map.controller.animateTo(punto)
            map.controller.setZoom(16.5)
        }
    }

    override fun onResume() {
        super.onResume()
        map.onResume()
    }

    override fun onPause() {
        super.onPause()
        map.onPause()
    }
}