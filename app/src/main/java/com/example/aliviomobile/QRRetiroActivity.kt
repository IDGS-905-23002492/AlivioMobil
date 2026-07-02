package com.example.aliviomobile

import android.graphics.Bitmap
import android.graphics.Color
import android.os.Bundle
import android.widget.ImageButton
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter

class QRRetiroActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_qr_retiro)

        val btnBackQR = findViewById<ImageButton>(R.id.btnBackQR)
        val ivCodigoQR = findViewById<ImageView>(R.id.ivCodigoQR)

        btnBackQR.setOnClickListener { finish() }

        // El texto o token que va a leer el escaner del kiosco físico de Aliv.io
        val informacionReceta = "ALIVIO-RECETA-RX-2026-00147-PACIENTE-MARIA"

        try {
            // Inicializar el escritor de ZXing para formato QR
            val escritorQR = QRCodeWriter()
            val matrizBits = escritorQR.encode(informacionReceta, BarcodeFormat.QR_CODE, 512, 512)

            val ancho = matrizBits.width
            val alto = matrizBits.height
            val mapaBits = Bitmap.createBitmap(ancho, alto, Bitmap.Config.RGB_565)

            // Pintar los pixeles de la matriz: Negro para los datos, Blanco para el fondo
            for (x in 0 until ancho) {
                for (y in 0 until alto) {
                    mapaBits.setPixel(x, y, if (matrizBits.get(x, y)) Color.BLACK else Color.WHITE)
                }
            }

            // Asignar el bitmap generado dinámicamente al componente visual
            ivCodigoQR.setImageBitmap(mapaBits)

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}