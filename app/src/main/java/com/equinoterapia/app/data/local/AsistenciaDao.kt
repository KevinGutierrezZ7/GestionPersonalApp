package com.equinoterapia.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AsistenciaDao {
    @Insert
    suspend fun insertarMarcado(asistencia: AsistenciaEntity)

    @Query("SELECT * FROM asistencia ORDER BY id DESC")
    fun obtenerTodo(): Flow<List<AsistenciaEntity>>

    @Query("DELETE FROM asistencia")
    suspend fun borrarTodo()

    @Update
    suspend fun actualizarMarcado(asistencia: AsistenciaEntity)

    @Query("SELECT * FROM asistencia WHERE horaSalida IS NULL OR horaSalida = '' ORDER BY id DESC LIMIT 1")
    suspend fun obtenerUltimaSinSalida(): AsistenciaEntity?

    @Query("SELECT * FROM asistencia ORDER BY id DESC LIMIT 1")
    suspend fun obtenerUltimoRegistroGeneral(): AsistenciaEntity?

}