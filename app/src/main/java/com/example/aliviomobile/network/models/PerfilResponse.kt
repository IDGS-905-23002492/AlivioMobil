package com.example.aliviomobile.network.models

import com.google.gson.annotations.SerializedName

// Respuesta exacta de GET /api/Auth/me
data class PerfilResponse(
    @SerializedName("id")
    val id: Int?,

    @SerializedName("email")
    val email: String?,

    @SerializedName("nombre")
    val nombre: String?,

    @SerializedName("apellidos")
    val apellidos: String?,

    @SerializedName("telefono")
    val telefono: String?,

    @SerializedName("ultimoAcceso")
    val ultimoAcceso: String?,

    @SerializedName("roles")
    val roles: List<RolItem>?,

    @SerializedName("permisos")
    val permisos: List<PermisoItem>?,

    @SerializedName("perfil")
    val perfil: PerfilDetalle?
) {
    // Nombre completo = nombre + apellidos
    fun getNombreDisplay(): String {
        val n = nombre?.trim() ?: ""
        val a = apellidos?.trim() ?: ""
        return when {
            n.isNotEmpty() && a.isNotEmpty() -> "$n $a"
            n.isNotEmpty() -> n
            else -> "Usuario"
        }
    }

    // Primer rol de la lista
    fun getRolDisplay(): String {
        return roles?.firstOrNull()?.nombre ?: ""
    }

    // Clave del rol para verificar acceso
    fun getRolClave(): String {
        return roles?.firstOrNull()?.clave ?: ""
    }

    // NSS del paciente
    fun getNss(): String {
        return perfil?.paciente?.nss ?: "—"
    }
}

data class RolItem(
    @SerializedName("nombre")
    val nombre: String?,

    @SerializedName("clave")
    val clave: String?
)

data class PermisoItem(
    @SerializedName("nombre")
    val nombre: String?,

    @SerializedName("clave")
    val clave: String?
)

data class PerfilDetalle(
    @SerializedName("paciente")
    val paciente: PacienteDetalle?,

    @SerializedName("medico")
    val medico: Any?,

    @SerializedName("dependiente")
    val dependiente: Any?
)

data class PacienteDetalle(
    @SerializedName("id")
    val id: Int?,

    @SerializedName("nss")
    val nss: String?,

    @SerializedName("curp")
    val curp: String?,

    @SerializedName("fechaNacimiento")
    val fechaNacimiento: String?,

    @SerializedName("genero")
    val genero: String?,

    @SerializedName("tipoSangre")
    val tipoSangre: String?,

    @SerializedName("alergias")
    val alergias: String?
)