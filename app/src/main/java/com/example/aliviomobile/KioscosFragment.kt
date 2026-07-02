package com.example.aliviomobile

import android.os.Bundle
import android.preference.PreferenceManager
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

class KioscosFragment : Fragment() {

    private lateinit var map: MapView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Cargar caché del agente de usuario de OpenStreetMap
        val ctx = requireActivity().applicationContext
        Configuration.getInstance().load(ctx, PreferenceManager.getDefaultSharedPreferences(ctx))

        val vista = inflater.inflate(R.layout.fragment_kioscos, container, false)

        // Botón volver modificado de tipo flecha delgada (<)
        val btnVolver = vista.findViewById<ImageButton>(R.id.btnVolverKioscos)
        btnVolver.setOnClickListener {
            val nav = activity?.findViewById<BottomNavigationView>(R.id.bottomNavigation)
            nav?.selectedItemId = R.id.nav_inicio
        }

        // Configuración e inyección de los Tiles del mapa interactivo
        map = vista.findViewById(R.id.mapaKioscos)
        map.setTileSource(TileSourceFactory.MAPNIK) // Mapea de forma nativa la URL de tiles que especificaste
        map.setMultiTouchControls(true)

        // Posicionamiento en coordenadas de prueba en tiempo real
        val coordenadasKiosco = GeoPoint(21.1226, -101.6807) // León, Gto.
        val mapController = map.controller
        mapController.setZoom(16.0)
        mapController.setCenter(coordenadasKiosco)

        // Dibujar el pin de geolocalización del Kiosco físico de Aliv.io
        val marker = Marker(map)
        marker.position = coordenadasKiosco
        marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
        marker.title = "Kiosco Aliv.io UMF-78"
        marker.subDescription = "Stock verificado en tiempo real"
        map.overlays.add(marker)

        return vista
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