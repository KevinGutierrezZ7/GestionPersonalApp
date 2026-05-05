package com.equinoterapia.app.data.network

import com.equinoterapia.app.domain.model.Carrera
import com.equinoterapia.app.domain.model.Universidad
import retrofit2.http.GET
import retrofit2.http.Path

interface UniversidadApiClient {
    @GET("api/universidades")
    suspend fun listarUniversidades(): List<Universidad>

    @GET("api/carreras/universidad/{id}")
    suspend fun listarCarrerasPorUniversidad(@Path("id") id: Int): List<Carrera>
}