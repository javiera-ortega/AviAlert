package com.avialert.domain.repository

import com.avialert.domain.model.Rol
import com.avialert.domain.model.Usuario

interface AuthRepository {
    suspend fun registrar(nombre: String, email: String, password: String, rol: Rol): Result<Usuario>
    suspend fun iniciarSesion(email: String, password: String): Result<Usuario>
    fun sesionActual(): Usuario?
    fun cerrarSesion()
}
