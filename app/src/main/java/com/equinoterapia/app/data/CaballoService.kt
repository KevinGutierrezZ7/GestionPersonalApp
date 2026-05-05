package com.equinoterapia.app.data

import com.equinoterapia.app.data.network.CaballoApiClient
import com.equinoterapia.app.domain.model.Caballo
import jakarta.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class CaballoService @Inject constructor(
    private val api: CaballoApiClient
) {
    suspend fun obtenerCaballos(): List<Caballo> = withContext(Dispatchers.IO) {
        try {
            val response = api.listarCaballos()
            if (response.isSuccessful) {
                response.body() ?: emptyList()
            } else {
                emptyList()
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
}