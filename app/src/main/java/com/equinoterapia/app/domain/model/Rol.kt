package com.equinoterapia.app.domain.model

data class Rol(
    val id: Long?,
    val nombreRol: String?, // Coincide con el private String nombreRol de Java
    val descripcion: String?
)