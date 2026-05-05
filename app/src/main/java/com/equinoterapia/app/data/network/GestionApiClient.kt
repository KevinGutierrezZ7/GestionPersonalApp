package com.equinoterapia.app.data.network

import com.equinoterapia.app.domain.model.ResumenRol
import com.equinoterapia.app.domain.model.Rol
import com.equinoterapia.app.domain.model.UsuarioDetalle
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.Path
import retrofit2.http.Query

interface GestionApiClient {
    @GET("api/gestion/lista-personal") suspend fun obtenerListaPersonal(): Response<List<UsuarioDetalle>>
    @PATCH("api/gestion/{id}/estado") suspend fun actualizarEstadoUsuario(@Path("id") id: Long, @Query("nuevoEstado") estado: String): Response<Unit>
    @GET("api/gestion/roles") suspend fun obtenerRoles(): Response<List<Rol>>
    @PATCH("api/gestion/{idUsuario}/rol")
    suspend fun actualizarRolUsuario(@Path("idUsuario") idUsuario: Long, @Query("idRol") idRol: Long): Response<Unit>
    @GET("api/gestion/resumen-roles") suspend fun obtenerResumenRoles(): Response<List<ResumenRol>>
}