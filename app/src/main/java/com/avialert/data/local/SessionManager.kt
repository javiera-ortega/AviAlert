package com.avialert.data.local

import android.content.Context
import com.avialert.domain.model.Rol
import com.avialert.domain.model.Usuario
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/** Guarda la sesion activa (sin contraseña) en almacenamiento privado de la app. */
@Singleton
class SessionManager @Inject constructor(@ApplicationContext context: Context) {
    private val prefs = context.getSharedPreferences("avialert_session", Context.MODE_PRIVATE)

    fun guardarSesion(usuario: Usuario) {
        prefs.edit()
            .putLong(KEY_ID, usuario.id)
            .putString(KEY_NOMBRE, usuario.nombre)
            .putString(KEY_EMAIL, usuario.email)
            .putString(KEY_ROL, usuario.rol.name)
            .apply()
    }

    fun obtenerSesion(): Usuario? {
        val id = prefs.getLong(KEY_ID, -1L)
        if (id == -1L) return null
        val nombre = prefs.getString(KEY_NOMBRE, null) ?: return null
        val email = prefs.getString(KEY_EMAIL, null) ?: return null
        val rol = prefs.getString(KEY_ROL, null)?.let { runCatching { Rol.valueOf(it) }.getOrNull() } ?: return null
        return Usuario(id, nombre, email, rol)
    }

    fun cerrarSesion() = prefs.edit().clear().apply()

    private companion object {
        const val KEY_ID = "id"
        const val KEY_NOMBRE = "nombre"
        const val KEY_EMAIL = "email"
        const val KEY_ROL = "rol"
    }
}
