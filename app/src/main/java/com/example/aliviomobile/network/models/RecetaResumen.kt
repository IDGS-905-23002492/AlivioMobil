package com.example.aliviomobile.network.models

import com.google.gson.annotations.SerializedName

data class RecetaResumen(
    @SerializedName("id")
    val id: String?,
    @SerializedName("folio")
    val folio: String?,
    @SerializedName("estatus")
    val estatus: String?,
    @SerializedName("estado")
    val estado: String?,
    @SerializedName("fechaEmision")
    val fechaEmision: String?,
    @SerializedName("medico")
    val medico: String?
)