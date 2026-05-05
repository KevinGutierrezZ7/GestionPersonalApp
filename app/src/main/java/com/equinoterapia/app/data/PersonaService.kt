package com.equinoterapia.app.data

import com.equinoterapia.app.core.Constants
import com.equinoterapia.app.data.network.PersonaApiClient
import com.equinoterapia.app.domain.model.Persona
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class PersonaService {

    private val api = Retrofit.Builder()
        .baseUrl(Constants.BASE_URL)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(PersonaApiClient::class.java)

    // 'suspend' permite que la función corra en una corrutina
    suspend fun registrarPersona(persona: Persona): Persona? {
        return try {
            val respuesta = api.crearPersona(persona)
            if (respuesta.isSuccessful) {
                respuesta.body() // Aquí viene el objeto con el ID que asignó la DB
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }
}