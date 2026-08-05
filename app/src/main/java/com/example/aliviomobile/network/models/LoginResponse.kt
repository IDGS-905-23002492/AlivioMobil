package com.example.aliviomobile.network.models

import com.google.gson.annotations.SerializedName

// Ajusta los nombres según lo que devuelva exactamente tu API
data class LoginResponse(
    @SerializedName("token")
    val token: String?,

    @SerializedName("refreshToken")
    val refreshToken: String?,

    @SerializedName("role")
    val role: String?,          // Ej: "Paciente", "Dependiente", "Admin", "Medico"

    @SerializedName("userId")
    val userId: String?,

    @SerializedName("nombre")
    val nombre: String?,

    @SerializedName("email")
    val email: String?,

    @SerializedName("message")
    val message: String?        // Para mensajes de error del servidor
)