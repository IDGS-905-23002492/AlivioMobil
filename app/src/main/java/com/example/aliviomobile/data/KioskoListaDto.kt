package com.example.aliviomobile.data

import com.google.gson.annotations.SerializedName

data class KioskoPublicoDto(
    @SerializedName("id")
    val id: Int?,

    @SerializedName("codigo")
    val codigo: String?,

    @SerializedName("nombre")
    val nombre: String?,

    @SerializedName("direccion")
    val direccion: String?,

    @SerializedName("latitud")
    val latitud: Double?,

    @SerializedName("longitud")
    val longitud: Double?,

    @SerializedName("conectado")
    val conectado: Boolean = false,

    @SerializedName("activo")
    val activo: Boolean = true,

    @SerializedName("estado")
    val estado: String?,

    @SerializedName("status")
    val status: String?,

    @SerializedName("descripcion")
    val descripcion: String?,

    @SerializedName("ubicacion")
    val ubicacion: String?
) {
    fun getNombreDisplay()    = nombre    ?: codigo ?: "Kiosco"
    fun getDireccionDisplay() = direccion ?: "Sin dirección"
    fun isEnLinea()           = conectado || activo
}