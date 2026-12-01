package com.avialert.data.remote.api

import com.avialert.data.remote.dto.AlertaDto
import com.avialert.data.remote.dto.AtenderRequestDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/** Microservicio propio ms-alertas (Spring Boot, puerto 8082). */
interface AlertasApi {
    @GET("api/alertas")
    suspend fun listar(@Query("atendida") atendida: Boolean? = null): List<AlertaDto>

    @PUT("api/alertas/{id}/atender")
    suspend fun atender(@Path("id") id: Long, @Body body: AtenderRequestDto): AlertaDto
}
