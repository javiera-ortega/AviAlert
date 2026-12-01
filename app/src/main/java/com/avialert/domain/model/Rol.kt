package com.avialert.domain.model

enum class Rol(val etiqueta: String) {
    OPERARIO("Operario"),
    SUPERVISOR("Supervisor"),
    JEFATURA("Jefatura");

    /** Regla de negocio: solo supervisor y jefatura crean o editan galpones. */
    val puedeGestionarGalpones: Boolean get() = this != OPERARIO
}
