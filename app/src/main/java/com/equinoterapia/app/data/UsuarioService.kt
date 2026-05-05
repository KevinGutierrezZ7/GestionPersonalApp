package com.equinoterapia.app.data

import com.equinoterapia.app.core.Constants
import com.equinoterapia.app.data.network.UsuarioController
import com.equinoterapia.app.domain.model.DatosAcademicos
import com.equinoterapia.app.domain.model.Persona
import com.equinoterapia.app.domain.model.RolResponse
import com.equinoterapia.app.domain.model.Usuario
import jakarta.inject.Inject
import okhttp3.OkHttpClient
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class UsuarioService @Inject constructor(){
    //añadido por que tarda el email
    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS) // Tiempo para conectar
        .readTimeout(60, TimeUnit.SECONDS)    // Tiempo para recibir datos
        .writeTimeout(60, TimeUnit.SECONDS)   // Tiempo para enviar datos
        .build()

    private val api = Retrofit.Builder()
        .baseUrl(Constants.BASE_URL)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(UsuarioController::class.java)

    suspend fun registrarUsuario(usuario: Usuario): Usuario? {
        return try {
            val respuesta = api.crearUsuario(usuario)
            if (respuesta.isSuccessful) {
                respuesta.body()
            } else {

                null
            }
        } catch (e: Exception) {
            android.util.Log.e("API_DEBUG", "FALLO CRÍTICO: ${e.message}")
            null
        }
    }

    suspend fun hacerLogin(usuario: Usuario): retrofit2.Response<Usuario>? {
        return try {
            api.login(usuario)
        } catch (e: Exception) {
            android.util.Log.e("API_DEBUG", "Error de red: ${e.message}")
            null
        }
    }
    suspend fun obtenerDatosPersonales(usuarioId: Int): Persona? {
        return try {
            val respuesta = api.obtenerDatosPersonales(usuarioId)
            if (respuesta.isSuccessful) {
                respuesta.body() // Retorna el PersonaDTO que viene del Back
            } else {
                android.util.Log.e("API_DEBUG", "Error en respuesta: ${respuesta.code()}")
                null
            }
        } catch (e: Exception) {
            android.util.Log.e("API_DEBUG", "Error de red al obtener datos: ${e.message}")
            null
        }
    }
    suspend fun actualizarDatosPersonales(usuarioId: Int, persona: Persona): Persona? {
        return try {
            val respuesta = api.actualizarDatosPersonales(usuarioId, persona)
            if (respuesta.isSuccessful) {
                respuesta.body()
            } else {
                android.util.Log.e("API_DEBUG", "Error al actualizar: ${respuesta.code()} - ${respuesta.errorBody()?.string()}")
                null
            }
        } catch (e: Exception) {
            android.util.Log.e("API_DEBUG", "Error de red al actualizar: ${e.message}")
            null
        }
    }
    suspend fun obtenerRolUsuario(usuarioId: Int): retrofit2.Response<RolResponse>? {
        return try {
            api.obtenerRolUsuario(usuarioId)
        } catch (e: Exception) {
            android.util.Log.e("API_DEBUG", "Error al obtener rol: ${e.message}")
            null
        }
    }
    suspend fun actualizarCarreraUsuario(usuarioId: Int, carreraId: Int): Boolean {
        return try {
            val body = mapOf("id_carrera" to carreraId)
            val respuesta = api.actualizarCarrera(usuarioId, body)
            respuesta.isSuccessful
        } catch (e: Exception) {
            android.util.Log.e("API_DEBUG", "Error al actualizar carrera: ${e.message}")
            false
        }
    }
    suspend fun obtenerDatosAcademicos(usuarioId: Int): DatosAcademicos? {
        return try {
            val respuesta = api.obtenerDatosAcademicos(usuarioId)
            if (respuesta.isSuccessful) {
                respuesta.body()
            } else {
                android.util.Log.e("API_DEBUG", "Error al obtener datos académicos: ${respuesta.code()}")
                null
            }
        } catch (e: Exception) {
            android.util.Log.e("API_DEBUG", "Error de red al obtener datos académicos: ${e.message}")
            null
        }
    }
    suspend fun hacerLoginGoogle(token: String): Response<Usuario>? {
        return try {
            val body = mapOf("idToken" to token)
            api.loginGoogle(body)
        } catch (e: Exception) {
            android.util.Log.e("API_DEBUG", "Error de red en Google Login: ${e.message}")
            null
        }
    }

}