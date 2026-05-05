package com.equinoterapia.app.data.network


import com.equinoterapia.app.domain.model.DatosAcademicos
import com.equinoterapia.app.domain.model.Persona
import com.equinoterapia.app.domain.model.RolResponse
import com.equinoterapia.app.domain.model.Usuario
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface UsuarioController {
    @POST("api/usuarios")
    suspend fun crearUsuario(@Body usuario: Usuario): Response<Usuario>

    @POST("api/usuarios/login")
    suspend fun login(@Body usuario: Usuario): Response<Usuario>

    @POST("api/usuarios/login-google")
    suspend fun loginGoogle(@Body tokenData: Map<String, String>): Response<Usuario>

    @GET("api/usuarios/{id}/datos-personales")
    suspend fun obtenerDatosPersonales(@Path("id") id: Int): Response<Persona>

    @PUT("api/usuarios/{id}/datos-personales")
    suspend fun actualizarDatosPersonales(@Path("id") id: Int, @Body persona: Persona): Response<Persona>

    @GET("api/usuarios/{id}/rol")
    suspend fun obtenerRolUsuario(@Path("id") id: Int): Response<RolResponse>

    @GET("api/usuarios/{id}/datos-academicos")
    suspend fun obtenerDatosAcademicos(@Path("id") id: Int): Response<DatosAcademicos>

    @PUT("api/usuarios/{id}") suspend fun actualizarCarrera(@Path("id") id: Int, @Body carreraData: Map<String, Int>): Response<Void>

}