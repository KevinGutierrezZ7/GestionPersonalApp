package com.equinoterapia.app.data.network

import com.equinoterapia.app.domain.model.Asistencia
import com.equinoterapia.app.domain.model.TotalHorasResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface AsistenciaController {
    @POST("api/asistencias/guardar")
    suspend fun guardarAsistencia(@Body asistencia: Asistencia): Response<Void>

    // Obtener registros del usuario Abajo
    @GET("api/asistencias/usuario/{idUsuario}")
    suspend fun obtenerAsistenciasPorUsuario(@Path("idUsuario") idUsuario: Int): Response<List<Asistencia>>

    // Nuevo método para obtener solo la última asistencia
    @GET("api/asistencias/usuario/ultimo/{idUsuario}")
    suspend fun obtenerUltimaAsistencia(@Path("idUsuario") idUsuario: Int): Response<Asistencia>

    @PUT("api/asistencias/{id}")
    suspend fun actualizarSalida(@Path("id") id: Int, @Body asistencia: Asistencia): Response<Void>

    @GET("api/asistencias/usuario/total-horas/{idUsuario}")
    suspend fun obtenerTotalHoras(@Path("idUsuario") idUsuario: Int): Response<TotalHorasResponse>
}