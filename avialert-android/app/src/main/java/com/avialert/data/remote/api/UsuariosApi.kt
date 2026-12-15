package com.avialert.data.remote.api

import com.avialert.data.remote.dto.CambioPasswordRequestDto
import com.avialert.data.remote.dto.LoginRequestDto
import com.avialert.data.remote.dto.MensajeDto
import com.avialert.data.remote.dto.PerfilRequestDto
import com.avialert.data.remote.dto.RecuperacionDto
import com.avialert.data.remote.dto.RecuperarRequestDto
import com.avialert.data.remote.dto.RegistroRequestDto
import com.avialert.data.remote.dto.RestablecerRequestDto
import com.avialert.data.remote.dto.RolDto
import com.avialert.data.remote.dto.RolRequestDto
import com.avialert.data.remote.dto.SesionDto
import com.avialert.data.remote.dto.UsuarioAdminRequestDto
import com.avialert.data.remote.dto.UsuarioDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

/**
 * Microservicio propio ms-usuarios (Spring Boot, puerto 8083).
 * El token de sesion se agrega solo en cada peticion (TokenInterceptor en NetworkModule).
 */
interface UsuariosApi {

    // ---------- Autenticacion (publicos) ----------
    @POST("api/auth/login")
    suspend fun login(@Body body: LoginRequestDto): SesionDto

    @POST("api/auth/registro")
    suspend fun registrar(@Body body: RegistroRequestDto): SesionDto

    @POST("api/auth/recuperar")
    suspend fun recuperar(@Body body: RecuperarRequestDto): RecuperacionDto

    @POST("api/auth/restablecer")
    suspend fun restablecer(@Body body: RestablecerRequestDto): MensajeDto

    @POST("api/auth/logout")
    suspend fun logout(): Response<Unit>

    // ---------- Perfil propio ----------
    @GET("api/usuarios/me")
    suspend fun yo(): UsuarioDto

    @PUT("api/usuarios/me")
    suspend fun actualizarPerfil(@Body body: PerfilRequestDto): UsuarioDto

    @PUT("api/usuarios/me/password")
    suspend fun cambiarPassword(@Body body: CambioPasswordRequestDto): MensajeDto

    // ---------- Administracion (permiso GESTIONAR_USUARIOS) ----------
    @GET("api/usuarios")
    suspend fun listarUsuarios(): List<UsuarioDto>

    @POST("api/usuarios")
    suspend fun crearUsuario(@Body body: UsuarioAdminRequestDto): UsuarioDto

    @PUT("api/usuarios/{id}")
    suspend fun actualizarUsuario(@Path("id") id: Long, @Body body: UsuarioAdminRequestDto): UsuarioDto

    @DELETE("api/usuarios/{id}")
    suspend fun eliminarUsuario(@Path("id") id: Long): Response<Unit>

    @GET("api/roles")
    suspend fun listarRoles(): List<RolDto>

    @POST("api/roles")
    suspend fun crearRol(@Body body: RolRequestDto): RolDto

    @PUT("api/roles/{id}")
    suspend fun actualizarRol(@Path("id") id: Long, @Body body: RolRequestDto): RolDto

    @DELETE("api/roles/{id}")
    suspend fun eliminarRol(@Path("id") id: Long): Response<Unit>
}
