package com.equinoterapia.app.di

import android.content.Context
import com.equinoterapia.app.data.gestion.SessionManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class) // Esto dice que la base de datos vivirá mientras la App esté abierta
object DatabaseModule {
//    @Provides
//    @Singleton // Solo crea UNA instancia de la base de datos (ahorra memoria)
//    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
//        return Room.databaseBuilder(
//            context,
//            AppDatabase::class.java,
//            "asistencia_db" // Este es el nombre del archivo real en el celular
//        ).build()
//    }
//
//    @Provides
//    fun provideAsistenciaDao(db: AppDatabase) = db.asistenciaDao() // Esto permite que Hilt "regale" el DAO a cualquier ViewModel

    @Provides
    @Singleton
    fun provideSessionManager(@ApplicationContext context: Context): SessionManager {
        return SessionManager(context)
    }
}