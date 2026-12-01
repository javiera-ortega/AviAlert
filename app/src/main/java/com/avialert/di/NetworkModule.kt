package com.avialert.di

import com.avialert.BuildConfig
import com.avialert.data.remote.api.AlertasApi
import com.avialert.data.remote.api.GalponesApi
import com.avialert.data.remote.api.OpenMeteoApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

/**
 * Crea un cliente Retrofit por cada servicio. Cada uno tiene su propia URL base:
 *  - ms-galpones  (propio)  -> BuildConfig.MS_GALPONES_URL
 *  - ms-alertas   (propio)  -> BuildConfig.MS_ALERTAS_URL
 *  - Open-Meteo   (externo) -> BuildConfig.OPEN_METEO_URL
 */
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideOkHttp(): OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .addInterceptor(
            // Muestra cada peticion/respuesta en Logcat (filtrar por "okhttp")
            HttpLoggingInterceptor().apply {
                level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY else HttpLoggingInterceptor.Level.NONE
            }
        )
        .build()

    private fun retrofit(baseUrl: String, client: OkHttpClient): Retrofit = Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    @Provides
    @Singleton
    fun provideGalponesApi(client: OkHttpClient): GalponesApi =
        retrofit(BuildConfig.MS_GALPONES_URL, client).create(GalponesApi::class.java)

    @Provides
    @Singleton
    fun provideAlertasApi(client: OkHttpClient): AlertasApi =
        retrofit(BuildConfig.MS_ALERTAS_URL, client).create(AlertasApi::class.java)

    @Provides
    @Singleton
    fun provideOpenMeteoApi(client: OkHttpClient): OpenMeteoApi =
        retrofit(BuildConfig.OPEN_METEO_URL, client).create(OpenMeteoApi::class.java)
}
