package com.avialert.util

import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.HttpException
import retrofit2.Response

/** Crea la excepcion que lanza Retrofit cuando el servidor responde con un codigo de error. */
fun httpError(codigo: Int, cuerpo: String = """{"error":"Error $codigo"}"""): HttpException =
    HttpException(Response.error<Any>(codigo, cuerpo.toResponseBody("application/json".toMediaType())))

fun respuestaError(codigo: Int, cuerpo: String): Response<Unit> =
    Response.error(codigo, cuerpo.toResponseBody("application/json".toMediaType()))
