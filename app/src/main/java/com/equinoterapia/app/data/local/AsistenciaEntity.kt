package com.equinoterapia.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "asistencia")
data class AsistenciaEntity (
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val idUsuario: String? = null, // O Int, según cómo manejes tus usuarios
    val fecha: String,
    val horaEntrada: String,
    val horaSalida: String? = null // Puede ser nulo si aún no ha marcado salida
)


