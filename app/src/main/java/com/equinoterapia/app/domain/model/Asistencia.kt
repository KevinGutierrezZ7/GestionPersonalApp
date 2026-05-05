package com.equinoterapia.app.domain.model

data class Asistencia(
    val id: Int? = null,             // El ID que genera la base de datos
    val idUsuario: Int,
    val fecha: String? = null,       // La fecha que viene del back "2026-03-14"
    val horaEntrada: String? = null,
    val horaSalida: String? = null
)
