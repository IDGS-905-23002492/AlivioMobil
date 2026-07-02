package com.example.aliviomobile

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

class RecetasActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_recetas)

        val btnVerQR = findViewById<android.widget.Button>(R.id.btnVerQR)
        btnVerQR.setOnClickListener {
            val intent = Intent(this, QRRetiroActivity::class.java)
            startActivity(intent)
        }
    }
}