package com.avialert.data.local

import android.content.Context
import com.avialert.domain.model.Permiso
import com.avialert.domain.model.Rol
import com.avialert.domain.model.Usuario
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Almacenamiento local de la sesion (SharedPreferences privadas): token del microservicio
 * y datos del usuario con su rol. Nunca se guarda la contraseña.
 * La foto de perfil va en otro archivo para que no se borre al cerrar sesion.
 */
@Singleton
class SessionManager @Inject constructor(@ApplicationContext context: Context) {
    private val prefs = context.getSharedPreferences("avialert_session", Context.MODE_PRIVATE)
    private val fotos = context.getSharedPreferences("avialert_fotos_perfil", Context.MODE_PRIVATE)

    fun guardarSesion(token: String, usuario: Usuario) {
        prefs.edit().putString(KEY_TOKEN, token).apply()
        actualizarUsuario(usuario)
    }

    /** Actualiza los datos del usuario manteniendo el token (ej: despues de editar el perfil). */
    fun actualizarUsuario(usuario: Usuario) {
        prefs.edit()
            .putLong(KEY_ID, usuario.id)
            .putString(KEY_NOMBRE, usuario.nombre)
            .putString(KEY_EMAIL, usuario.email)
            .putString(KEY_TELEFONO, usuario.telefono)
            .putLong(KEY_ROL_ID, usuario.rol.id)
            .putString(KEY_ROL_CODIGO, usuario.rol.codigo)
            .putString(KEY_ROL_NOMBRE, usuario.rol.etiqueta)
            .putString(KEY_ROL_PERMISOS, Permiso.aTexto(usuario.rol.permisos))
            .apply()
    }

    fun token(): String? = prefs.getString(KEY_TOKEN, null)

    fun obtenerSesion(): Usuario? {
        if (token() == null) return null
        val id = prefs.getLong(KEY_ID, -1L)
        if (id == -1L) return null
        val nombre = prefs.getString(KEY_NOMBRE, null) ?: return null
        val email = prefs.getString(KEY_EMAIL, null) ?: return null
        val rolCodigo = prefs.getString(KEY_ROL_CODIGO, null) ?: return null
        val rol = Rol(
            id = prefs.getLong(KEY_ROL_ID, 0L),
            codigo = rolCodigo,
            etiqueta = prefs.getString(KEY_ROL_NOMBRE, rolCodigo) ?: rolCodigo,
            permisos = Permiso.desdeTexto(prefs.getString(KEY_ROL_PERMISOS, ""))
        )
        return Usuario(id, nombre, email, rol, telefono = prefs.getString(KEY_TELEFONO, null))
    }

    fun cerrarSesion() = prefs.edit().clear().apply()

    fun fotoPerfil(usuarioId: Long): String? = fotos.getString("foto_$usuarioId", null)

    fun guardarFotoPerfil(usuarioId: Long, uri: String?) {
        fotos.edit().putString("foto_$usuarioId", uri).apply()
    }

    private companion object {
        const val KEY_TOKEN = "token"
        const val KEY_ID = "id"
        const val KEY_NOMBRE = "nombre"
        const val KEY_EMAIL = "email"
        const val KEY_TELEFONO = "telefono"
        const val KEY_ROL_ID = "rol_id"
        const val KEY_ROL_CODIGO = "rol_codigo"
        const val KEY_ROL_NOMBRE = "rol_nombre"
        const val KEY_ROL_PERMISOS = "rol_permisos"
    }
}
