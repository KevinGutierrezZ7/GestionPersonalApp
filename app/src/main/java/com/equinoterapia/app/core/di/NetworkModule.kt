package com.equinoterapia.app.core.di

import com.equinoterapia.app.core.Constants
import com.equinoterapia.app.data.network.CaballoApiClient
import com.equinoterapia.app.data.network.GestionApiClient
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import javax.inject.Singleton
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        return OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS) // Evita que se quede colgado si no hay internet
            .readTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(): Retrofit {
        return Retrofit.Builder()
            .baseUrl(Constants.BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @Provides
    @Singleton
    fun provideGestionApiClient(retrofit: Retrofit): GestionApiClient {
        return retrofit.create(GestionApiClient::class.java)
    }

    @Provides
    @Singleton
    fun provideCaballoApiClient(retrofit: Retrofit): CaballoApiClient {
        return retrofit.create(CaballoApiClient::class.java)
    }

}