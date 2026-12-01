package com.avialert.data.remote.api

import com.avialert.data.remote.dto.GalponDto
import com.avialert.data.remote.dto.GalponRequestDto
import com.avialert.data.remote.dto.MedicionDto
import com.avialert.data.remote.dto.MedicionRequestDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

/** Microservicio propio ms-galpones (Spring Boot, puerto 8081). */
interface GalponesApi {
    @GET("api/galpones")
    suspend fun listar(): List<GalponDto>

    @GET("api/galpones/{id}")
    suspend fun obtener(@Path("id") id: Long): GalponDto

    @POST("api/galpones")
    suspend fun crear(@Body body: GalponRequestDto): GalponDto

    @PUT("api/galpones/{id}")
    suspend fun actualizar(@Path("id") id: Long, @Body body: GalponRequestDto): GalponDto

    @DELETE("api/galpones/{id}")
    suspend fun eliminar(@Path("id") id: Long): Response<Unit>

    @GET("api/galpones/{id}/mediciones")
    suspend fun mediciones(@Path("id") id: Long): List<MedicionDto>

    @POST("api/galpones/{id}/mediciones")
    suspend fun registrarMedicion(@Path("id") id: Long, @Body body: MedicionRequestDto): MedicionDto
}
