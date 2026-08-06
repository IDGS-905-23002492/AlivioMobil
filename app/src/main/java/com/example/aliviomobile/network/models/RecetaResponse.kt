package com.example.aliviomobile.network.models

import com.google.gson.annotations.SerializedName

data class RecetaResponse(
    @SerializedName("id") val id: Int?,
    @SerializedName("folio") val folio: String?,
    @SerializedName("nombreMedico") val nombreMedico: String?,
    @SerializedName("nombrePaciente") val nombrePaciente: String?,
    @SerializedName("fechaEmision") val fechaEmision: String?,
    @SerializedName("fechaExpiracion") val fechaExpiracion: String?,
    @SerializedName("estatus") val estatus: String?,
    @SerializedName("medicamentos") val medicamentos: List<MedicamentoRecetadoDto>? = null
) {
    fun getFolioDisplay() = folio ?: "Sin folio"
    fun getMedicoDisplay() = nombreMedico ?: "Sin médico"
    fun getEstatusDisplay() = estatus ?: "Pendiente"
    fun getFechaExpDisplay() = fechaExpiracion?.take(10) ?: fechaEmision?.take(10) ?: ""

    fun isListaParaRecoger(): Boolean {
        return estatus?.equals("Lista", ignoreCase = true) == true ||
                estatus?.equals("Listo", ignoreCase = true) == true ||
                estatus?.equals("Completada", ignoreCase = true) == true
    }

    fun isPendiente(): Boolean {
        return estatus?.equals("Pendiente", ignoreCase = true) == true
    }

    fun isParcial(): Boolean {
        return estatus?.equals("Parcial", ignoreCase = true) == true
    }
}

data class MedicamentoRecetadoDto(
    @SerializedName("medicamentoId") val medicamentoId: Int?,
    @SerializedName("nombreMedicamento") val nombreMedicamento: String?,
    @SerializedName("dosificacion") val dosificacion: String?,
    @SerializedName("frecuencia") val frecuencia: String?,
    @SerializedName("duracion") val duracion: String?,
    @SerializedName("indicaciones") val indicaciones: String?,
    @SerializedName("cantidadRecetada") val cantidadRecetada: Int?,
    @SerializedName("cantidadSurtida") val cantidadSurtida: Int?
)