package com.equinoterapia.app.domain.model

data class Persona(
    val id: Int? = null,
    val nombre: String? =null,
    val apellidoPaterno: String? =null,
    val apellidoMaterno: String? =null,
    val celular: String? =null,
    val fechaNacimiento: String? =null,
    val cedula: String? =null
)
