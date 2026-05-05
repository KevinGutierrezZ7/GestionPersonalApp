package com.equinoterapia.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [AsistenciaEntity::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun asistenciaDao(): AsistenciaDao
}