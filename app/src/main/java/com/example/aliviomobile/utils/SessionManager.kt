package com.example.aliviomobile.utils

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    companion object {
        private const val PREFS_NAME   = "alivio_session"
        private const val KEY_TOKEN    = "token"
        private const val KEY_LOGGED   = "is_logged_in"
        private const val KEY_NOMBRE   = "nombre"
        private const val KEY_ROL      = "rol"
    }

    // Llamado al hacer login
    fun saveSession(token: String) {
        prefs.edit().apply {
            putString(KEY_TOKEN,   token)
            putBoolean(KEY_LOGGED, true)
            apply()
        }
    }

    // Llamado después de cargar el perfil con GET /api/Auth/me
    fun saveNombreYRol(nombre: String, rol: String) {
        prefs.edit().apply {
            putString(KEY_NOMBRE, nombre)
            putString(KEY_ROL,    rol)
            apply()
        }
    }

    fun clearSession() {
        prefs.edit().clear().apply()
    }

    fun getToken()       = prefs.getString(KEY_TOKEN,  null)
    fun getNombre()      = prefs.getString(KEY_NOMBRE, "Usuario")
    fun getRol()         = prefs.getString(KEY_ROL,    "")
    fun isLoggedIn()     = prefs.getBoolean(KEY_LOGGED, false)
    fun getBearerToken() = "Bearer ${getToken()}"
}