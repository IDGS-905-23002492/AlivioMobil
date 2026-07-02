package com.example.aliviomobile

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.fragment.app.Fragment

class RecetasFragment : Fragment() {
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val vista = inflater.inflate(R.layout.fragment_recetas, container, false)

        val btnVerQR = vista.findViewById<Button>(R.id.btnVerQRDeMódulo)
        btnVerQR.setOnClickListener {
            val intent = Intent(activity, QRRetiroActivity::class.java)
            startActivity(intent)
        }

        return vista
    }
}