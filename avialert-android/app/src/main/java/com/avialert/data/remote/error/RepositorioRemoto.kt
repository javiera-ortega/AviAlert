package com.avialert.data.remote.error

import com.avialert.domain.error.AppException
import com.google.gson.JsonParseException
import retrofit2.HttpException
import java.io.IOException

/**
 * Clase base abstracta (HERENCIA) de los repositorios que llaman a microservicios.
 * Centraliza el manejo de excepciones con try-catch: cada subclase solo escribe
 * `llamar { api.algo() }` y recibe errores ya traducidos a AppException.
 */
abstract class RepositorioRemoto {

    protected suspend fun <T> llamar(accion: suspend () -> T): T = try {
        accion()
    } catch (e: HttpException) {
        // El servidor respondio con un codigo de error (4xx / 5xx)
        throw ErroresHttp.traducir(e.code(), e.response()?.errorBody()?.string())
    } catch (e: IOException) {
        // No hubo respuesta: sin red, servidor apagado o timeout
        throw AppException.SinConexion(e)
    } catch (e: JsonParseException) {
        // El servidor respondio algo que no se pudo convertir al DTO
        throw AppException.ErrorServidor(200, "Respuesta inesperada del servidor")
    }

    /** Igual que [llamar] pero envuelto en Result, para usar con onSuccess / onFailure. */
    protected suspend fun <T> intentar(accion: suspend () -> T): Result<T> = try {
        Result.success(llamar(accion))
    } catch (e: AppException) {
        Result.failure(e)
    }
}
