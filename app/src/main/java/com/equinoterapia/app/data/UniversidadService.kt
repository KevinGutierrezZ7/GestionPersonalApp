package com.equinoterapia.app.data

import com.equinoterapia.app.core.Constants
import com.equinoterapia.app.data.network.UniversidadApiClient
import com.equinoterapia.app.domain.model.Carrera
import com.equinoterapia.app.domain.model.Universidad
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class UniversidadService {
    private val api = Retrofit.Builder()
        .baseUrl(Constants.BASE_URL)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(UniversidadApiClient::class.java)

    suspend fun obtenerUniversidades(): List<Universidad> {
        return try {
            val lista = api.listarUniversidades()
            lista
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun obtenerCarreras(universidadId: Int): List<Carrera> {
        return try {
            api.listarCarrerasPorUniversidad(universidadId)
        } catch (e: Exception) {
            emptyList()
        }
    }
}