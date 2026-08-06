package com.example.aliviomobile.network.models

import com.google.gson.annotations.SerializedName

data class RecetaResponse(
    @SerializedName("id")
    val id: Int?,

    @SerializedName("folio")
    val folio: String?,

    @SerializedName("nombreMedico")
    val nombreMedico: String?,

    @SerializedName("nombrePaciente")
    val nombrePaciente: String?,

    @SerializedName("fechaEmision")
    val fechaEmision: String?,

    @SerializedName("fechaExpiracion")
    val fechaExpiracion: String?,

    @SerializedName("estatus")
    val estatus: String?,

    // Campos opcionales por si el detalle trae más info
    @SerializedName("medicamentos")
    val medicamentos: List<MedicamentoReceta>? = null,

    @SerializedName("clinica")
    val clinica: String? = null
) {
    fun getFolioDisplay()  = folio ?: "Sin folio"
    fun getMedicoDisplay() = nombreMedico ?: "Sin médico"
    fun getEstatusDisplay() = estatus ?: "Pendiente"

    // La fecha de expiración para mostrar (solo primeros 10 chars: yyyy-MM-dd)
    fun getFechaExpDisplay() = fechaExpiracion?.take(10) ?: fechaEmision?.take(10) ?: ""

    // "Activa" = lista para recoger en este sistema
    fun isListaParaRecoger(): Boolean {
        val s = getEstatusDisplay().lowercase()
        return s == "activa" || s.contains("lista") || s.contains("liberada")
    }

    fun isPendiente(): Boolean {
        val s = getEstatusDisplay().lowercase()
        return s.contains("pendiente")
    }

    fun isParcial(): Boolean {
        val s = getEstatusDisplay().lowercase()
        return s.contains("parcial")
    }
}

data class MedicamentoReceta(
    @SerializedName("nombre")
    val nombre: String?,

    @SerializedName("cantidad")
    val cantidad: Int?,

    @SerializedName("dosis")
    val dosis: String?
)