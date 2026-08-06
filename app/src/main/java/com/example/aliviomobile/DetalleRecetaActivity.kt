package com.example.aliviomobile

import android.content.ContentValues
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.widget.Button
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.aliviomobile.network.RetrofitClient
import com.example.aliviomobile.network.models.RecetaResponse
import com.example.aliviomobile.utils.SessionManager
import com.google.zxing.BarcodeFormat
import com.google.zxing.MultiFormatWriter
import com.google.zxing.common.BitMatrix
import kotlinx.coroutines.launch
import java.io.OutputStream

class DetalleRecetaActivity : AppCompatActivity() {

    private var recetaActual: RecetaResponse? = null
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detalle_receta)

        sessionManager = SessionManager(this)

        val recetaId = intent.getIntExtra("RECETA_ID", -1)
        val token = sessionManager.getBearerToken()

        findViewById<ImageButton>(R.id.btnVolver).setOnClickListener { finish() }
        findViewById<Button>(R.id.btnDescargarPDF).setOnClickListener {
            recetaActual?.let { generarPDFReceta(it) } ?: Toast.makeText(this, "Cargando datos...", Toast.LENGTH_SHORT).show()
        }

        if (recetaId != -1) {
            cargarDetalleReceta(token, recetaId)
        } else {
            Toast.makeText(this, "ID de receta no válido", Toast.LENGTH_SHORT).show()
        }
    }

    private fun cargarDetalleReceta(token: String, id: Int) {
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.instance.getRecetaDetalle(token, id)
                if (response.isSuccessful && response.body() != null) {
                    recetaActual = response.body()
                    mostrarDatosEnPantalla(recetaActual!!)
                } else {
                    Toast.makeText(
                        this@DetalleRecetaActivity,
                        "Error al obtener receta (${response.code()})",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    this@DetalleRecetaActivity,
                    "Error de red: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun mostrarDatosEnPantalla(receta: RecetaResponse) {
        findViewById<TextView>(R.id.tvTituloFolio).text = "Folio: ${receta.getFolioDisplay()}"
        findViewById<TextView>(R.id.tvMedicoDetalle).text = "Dr(a). ${receta.getMedicoDisplay()}"
        findViewById<TextView>(R.id.tvPacienteDetalle).text = "Paciente: ${receta.nombrePaciente ?: "N/A"}"
        findViewById<TextView>(R.id.tvFechasDetalle).text = "Emisión: ${receta.fechaEmision?.take(10)} | Vence: ${receta.getFechaExpDisplay()}"

        val container = findViewById<LinearLayout>(R.id.containerMedicamentos)
        container.removeAllViews()

        receta.medicamentos?.forEach { med ->
            val itemView = layoutInflater.inflate(android.R.layout.simple_list_item_2, container, false)

            val text1 = itemView.findViewById<TextView>(android.R.id.text1)
            val text2 = itemView.findViewById<TextView>(android.R.id.text2)

            text1.text = "${med.nombreMedicamento ?: "Medicamento"} (${med.cantidadRecetada ?: 1} uds.)"
            text2.text = "Dosis: ${med.dosificacion} | Frecuencia: ${med.frecuencia}\nDuración: ${med.duracion}\nIndicaciones: ${med.indicaciones ?: "Sin indicaciones"}"

            text1.setTextColor(Color.BLACK)
            text1.textSize = 15f
            text2.setTextColor(Color.DKGRAY)

            itemView.setPadding(0, 16, 0, 16)
            container.addView(itemView)
        }
    }

    private fun generarPDFReceta(receta: RecetaResponse) {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas: Canvas = page.canvas

        val paint = Paint()
        val titlePaint = Paint().apply {
            color = Color.parseColor("#1E3A8A")
            textSize = 20f
            isFakeBoldText = true
        }
        val textPaint = Paint().apply {
            color = Color.BLACK
            textSize = 12f
        }

        var y = 50f

        // Encabezado
        canvas.drawText("ALIVIO - Receta Médica Digital", 40f, y, titlePaint)
        y += 30f
        paint.color = Color.LTGRAY
        canvas.drawLine(40f, y, 555f, y, paint)
        y += 25f

        // Datos principales
        canvas.drawText("Folio: ${receta.getFolioDisplay()}", 40f, y, textPaint)
        canvas.drawText("Estatus: ${receta.getEstatusDisplay()}", 250f, y, textPaint)
        y += 20f
        canvas.drawText("Médico: ${receta.getMedicoDisplay()}", 40f, y, textPaint)
        y += 20f
        canvas.drawText("Paciente: ${receta.nombrePaciente ?: "N/A"}", 40f, y, textPaint)
        y += 20f
        canvas.drawText("Fecha Emisión: ${receta.fechaEmision?.take(10)}", 40f, y, textPaint)
        canvas.drawText("Vencimiento: ${receta.getFechaExpDisplay()}", 250f, y, textPaint)

        val contenidoQR = receta.getFolioDisplay() ?: receta.id.toString()
        val qrBitmap = generarBitmapQR(contenidoQR, 110, 110)
        if (qrBitmap != null) {
            canvas.drawBitmap(qrBitmap, 430f, 80f, null)
        }

        y += 35f
        canvas.drawLine(40f, y, 555f, y, paint)
        y += 25f

        titlePaint.textSize = 14f
        canvas.drawText("Medicamentos Recetados:", 40f, y, titlePaint)
        y += 20f

        receta.medicamentos?.forEach { med ->
            textPaint.isFakeBoldText = true
            canvas.drawText("• ${med.nombreMedicamento} (Cant: ${med.cantidadRecetada})", 50f, y, textPaint)
            textPaint.isFakeBoldText = false
            y += 16f
            canvas.drawText("   Dosis: ${med.dosificacion} | Frecuencia: ${med.frecuencia} | Duración: ${med.duracion}", 50f, y, textPaint)
            y += 16f

            if (!med.indicaciones.isNullOrEmpty()) {
                canvas.drawText("   Indicaciones: ${med.indicaciones}", 50f, y, textPaint)
                y += 16f
            }
            y += 10f
        }

        pdfDocument.finishPage(page)

        val filename = "Receta_${receta.getFolioDisplay()}.pdf"
        try {
            val outputStream: OutputStream?
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, filename)
                    put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                }
                val uri = contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                outputStream = uri?.let { contentResolver.openOutputStream(it) }
            } else {
                val file = java.io.File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), filename)
                outputStream = java.io.FileOutputStream(file)
            }

            outputStream?.use {
                pdfDocument.writeTo(it)
                Toast.makeText(this, "PDF guardado en Descargas: $filename", Toast.LENGTH_LONG).show()
            }
        } catch (e: Exception) {
            Toast.makeText(this, "Error al guardar el PDF: ${e.message}", Toast.LENGTH_SHORT).show()
        } finally {
            pdfDocument.close()
        }
    }

    private fun generarBitmapQR(texto: String, ancho: Int, alto: Int): Bitmap? {
        return try {
            val bitMatrix: BitMatrix = MultiFormatWriter().encode(texto, BarcodeFormat.QR_CODE, ancho, alto)
            val bitmap = Bitmap.createBitmap(ancho, alto, Bitmap.Config.ARGB_8888)
            for (x in 0 until ancho) {
                for (y in 0 until alto) {
                    bitmap.setPixel(x, y, if (bitMatrix.get(x, y)) Color.BLACK else Color.WHITE)
                }
            }
            bitmap
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}