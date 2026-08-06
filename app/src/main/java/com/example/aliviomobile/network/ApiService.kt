package com.example.aliviomobile.network

import com.example.aliviomobile.data.KioskoPublicoDto
import com.example.aliviomobile.network.models.LoginRequest
import com.example.aliviomobile.network.models.LoginResponse
import com.example.aliviomobile.network.models.PerfilResponse
import com.example.aliviomobile.network.models.RecetaResumen
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

interface ApiService {

    // ── AUTH ──────────────────────────────────────────────
    @POST("api/Auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<LoginResponse>

    @POST("api/Auth/logout")
    suspend fun logout(
        @Header("Authorization") token: String
    ): Response<Unit>

    // Devuelve los datos del usuario autenticado
    // Respuesta incluye: id, nombre, email, rol, etc.
    @GET("api/Auth/me")
    suspend fun getPerfil(
        @Header("Authorization") token: String
    ): Response<PerfilResponse>

    // ── RECETAS ───────────────────────────────────────────
    // TODO: ajustar cuando confirmes el endpoint correcto
    // Posibles opciones según tu arquitectura:
    //   @GET("api/Recetas/mis-recetas")
    //   @GET("api/Pacientes/mis-recetas")
    //   @GET("api/Recetas")
    @GET("api/Recetas/mis-recetas")
    suspend fun getMisRecetas(
        @Header("Authorization") token: String
    ): Response<List<RecetaResumen>>

    // ── KIOSCOS PÚBLICOS ──────────────────────────────────
    @GET("api/publico/kioskos")
    suspend fun getKioskosPublicos(): Response<List<KioskoPublicoDto>>
}