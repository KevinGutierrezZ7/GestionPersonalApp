package com.equinoterapia.app.data

import com.equinoterapia.app.core.Constants
import com.equinoterapia.app.data.network.AsistenciaController
import com.equinoterapia.app.domain.model.Asistencia
import com.equinoterapia.app.domain.model.TotalHorasResponse
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class AsistenciaService {
    private val api = Retrofit.Builder()
        .baseUrl(Constants.BASE_URL) // Asegúrate que sea la misma IP
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(AsistenciaController::class.java)

    suspend fun enviarAsistencia(asistencia: Asistencia): Boolean {
        return try {
            val response = api.guardarAsistencia(asistencia)
            response.isSuccessful
        } catch (e: Exception) {
            false
        }
    }

    suspend fun obtenerHistorial(idUsuario: Int): List<Asistencia>? {
        return try {
            val response = api.obtenerAsistenciasPorUsuario(idUsuario)
            if (response.isSuccessful) {
                response.body() // Esto devuelve la lista de asistencias
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }
    suspend fun obtenerUltimaAsistencia(idUsuario: Int): Asistencia? {
        return try {
            val response = api.obtenerUltimaAsistencia(idUsuario)
            if (response.isSuccessful) {
                response.body() // Devuelve un solo objeto Asistencia
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }
    suspend fun registrarSalida(idAsistencia: Int, horaSalida: String): Boolean {
        return try {
            val asistenciaActualizada = Asistencia(
                idUsuario = 0, // No es necesario para el PUT, pero el data class lo pide
                horaSalida = horaSalida
            )
            val response = api.actualizarSalida(idAsistencia, asistenciaActualizada)
            response.isSuccessful
        } catch (e: Exception) {
            false
        }
    }
    suspend fun obtenerTotalHoras(idUsuario: Int): TotalHorasResponse? {
        return try {
            val response = api.obtenerTotalHoras(idUsuario)
            if (response.isSuccessful) {
                response.body() // Devuelve el objeto con idUsuario y totalAcumulado
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }

}