package com.equinoterapia.app.domain.model
import com.google.gson.annotations.SerializedName
import java.io.Serializable


data class UsuarioDetalle(
    val nombre: String?,
    val apellidoPaterno: String?,
    val apellidoMaterno: String?,
    val email: String?,
    val estado: String?,
    val nombreRol: String?,
    val idRol: Long?,
    val idUsuario: Long?,
    val idCarrera: Int?,
    val idUniversidad: Int?,
    @SerializedName("nombreCarrera")
    val carrera: String? ,
    @SerializedName("nombreUniversidad")
    val universidad: String?
): Serializable