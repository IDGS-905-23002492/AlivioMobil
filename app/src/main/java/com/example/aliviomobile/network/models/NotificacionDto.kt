package com.example.aliviomobile.network.models

import com.google.gson.annotations.SerializedName

data class NotificacionDto(
    @SerializedName("id")
    val id: Int?,

    @SerializedName("titulo")
    val titulo: String?,

    @SerializedName("mensaje")
    val mensaje: String?,

    @SerializedName("tipo")
    val tipo: String?,          // "receta", "recordatorio", "alerta", etc.

    @SerializedName("leida")
    val leida: Boolean = false,

    @SerializedName("fechaCreacion")
    val fechaCreacion: String?,

    @SerializedName("fecha")
    val fecha: String?,

    @SerializedName("createdAt")
    val createdAt: String?
) {
    fun getTituloDisplay()  = titulo  ?: "Notificación"
    fun getMensajeDisplay() = mensaje ?: ""
    fun getFechaDisplay()   = (fechaCreacion ?: fecha ?: createdAt)?.take(10) ?: ""
}

data class ResumenNotificaciones(
    @SerializedName("total")
    val total: Int?,

    @SerializedName("noLeidas")
    val noLeidas: Int?,

    @SerializedName("sinLeer")
    val sinLeer: Int?
) {
    fun getNoLeidasCount() = noLeidas ?: sinLeer ?: 0
}