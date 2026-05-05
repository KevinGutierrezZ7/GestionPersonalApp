package com.equinoterapia.app.data

import com.equinoterapia.app.data.network.GestionApiClient
import com.equinoterapia.app.domain.model.ResumenRol
import com.equinoterapia.app.domain.model.Rol
import com.equinoterapia.app.domain.model.UsuarioDetalle
import jakarta.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class GestionService @Inject constructor(private val api: GestionApiClient){

    suspend fun listarPersonal(): List<UsuarioDetalle>? = withContext(Dispatchers.IO) {
        try {
            val respuesta = api.obtenerListaPersonal()
            if (respuesta.isSuccessful) respuesta.body() else null
        } catch (e: Exception) {
            null
        }
    }

    suspend fun cambiarEstado(id: Long, estado: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val response = api.actualizarEstadoUsuario(id, estado)
            response.isSuccessful
        } catch (e: Exception) {
            false
        }
    }

    suspend fun obtenerRoles(): List<Rol> = withContext(Dispatchers.IO) {
        try {
            val respuesta = api.obtenerRoles()
            // Simplificado: si es exitoso devuelve el cuerpo, si no, lista vacía
            if (respuesta.isSuccessful) respuesta.body() ?: emptyList() else emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun asignarNuevoRol(idUsuario: Long, idRol: Long): Boolean = withContext(Dispatchers.IO) {
        try {
            api.actualizarRolUsuario(idUsuario, idRol).isSuccessful
        } catch (e: Exception) {
            false
        }
    }

    suspend fun obtenerResumenRoles(): List<ResumenRol>? = withContext(Dispatchers.IO) {
        try {
            val respuesta = api.obtenerResumenRoles()
            if (respuesta.isSuccessful) respuesta.body() else null
        } catch (e: Exception) {
            null
        }
    }

}