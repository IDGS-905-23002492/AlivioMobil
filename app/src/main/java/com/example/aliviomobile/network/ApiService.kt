package com.example.aliviomobile.network

import com.example.aliviomobile.data.KioskoPublicoDto
import com.example.aliviomobile.network.models.LoginRequest
import com.example.aliviomobile.network.models.LoginResponse
import com.example.aliviomobile.network.models.NotificacionDto
import com.example.aliviomobile.network.models.PerfilResponse
import com.example.aliviomobile.network.models.RecetaResponse
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // ── AUTH ──────────────────────────────────────────────
    @POST("api/Auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @POST("api/Auth/logout")
    suspend fun logout(@Header("Authorization") token: String): Response<Unit>

    @GET("api/Auth/me")
    suspend fun getPerfil(@Header("Authorization") token: String): Response<PerfilResponse>

    // ── RECETAS ───────────────────────────────────────────
    @GET("api/Recetas")
    suspend fun getMisRecetas(
        @Header("Authorization") token: String
    ): Response<List<RecetaResponse>>

    @GET("api/Recetas/{id}")
    suspend fun getRecetaDetalle(
        @Header("Authorization") token: String,
        @Path("id") id: Int
    ): Response<RecetaResponse>

    // ── KIOSCOS ───────────────────────────────────────────
    @GET("api/publico/kioskos")
    suspend fun getKioskosPublicos(): Response<List<KioskoPublicoDto>>

    @GET("api/publico/kioskos/{codigo}")
    suspend fun getKioscoDetalle(
        @Path("codigo") codigo: String
    ): Response<KioskoPublicoDto>

    // ── NOTIFICACIONES ────────────────────────────────────
    @GET("api/notificaciones")
    suspend fun getNotificaciones(
        @Header("Authorization") token: String
    ): Response<List<NotificacionDto>>

    @GET("api/notificaciones/resumen")
    suspend fun getResumenNotificaciones(
        @Header("Authorization") token: String
    ): Response<Any>

    @POST("api/notificaciones/{id}/leer")
    suspend fun marcarNotificacionLeida(
        @Header("Authorization") token: String,
        @Path("id") id: Int
    ): Response<Unit>

    @POST("api/notificaciones/leer-todas")
    suspend fun marcarTodasLeidas(
        @Header("Authorization") token: String
    ): Response<Unit>

    @POST("api/notificaciones/{id}/archivar")
    suspend fun archivarNotificacion(
        @Header("Authorization") token: String,
        @Path("id") id: Int
    ): Response<Unit>
}