package com.example.aliviomobile.data

import com.google.gson.annotations.SerializedName

data class KioskoPublicoDto(
    @SerializedName("id") val id: Int,
    @SerializedName("codigo") val codigo: String?,
    @SerializedName("nombre") val nombre: String,
    @SerializedName("institucion") val institucion: String?,
    @SerializedName("ubicacion") val ubicacion: String?,
    @SerializedName("latitud") val latitud: Double?,
    @SerializedName("longitud") val longitud: Double?,
    @SerializedName("conectado") val conectado: Boolean = false
)