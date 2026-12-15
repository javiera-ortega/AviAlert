package com.avialert.domain.model

data class Usuario(
    val id: Long,
    val nombre: String,
    val email: String,
    val rol: Rol,
    val telefono: String? = null,
    val activo: Boolean = true
) {
    /** Iniciales para el avatar cuando no hay foto (ej: "Ana Pérez" -> "AP"). */
    val iniciales: String
        get() = nombre.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
            .take(2).joinToString("") { it.first().uppercase() }
}
