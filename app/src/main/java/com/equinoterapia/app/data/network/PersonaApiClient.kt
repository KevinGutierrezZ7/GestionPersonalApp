package com.equinoterapia.app.data.network


import com.equinoterapia.app.domain.model.Persona
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.Response

interface PersonaApiClient {
    @POST("api/personas")
    suspend fun crearPersona(@Body persona: Persona): Response<Persona>
}