package com.equinoterapia.app.data.network

import com.equinoterapia.app.domain.model.Caballo
import retrofit2.Response
import retrofit2.http.GET

interface CaballoApiClient {
    @GET("api/caballos") suspend fun listarCaballos(): Response<List<Caballo>>
}