package com.avialert.domain.model

/**
 * Acciones que un rol puede tener habilitadas (mismos codigos que el enum Permiso de ms-usuarios).
 * Asi el administrador crea roles nuevos combinando permisos, sin cambiar el codigo de la app.
 */
enum class Permiso(val etiqueta: String, val descripcion: String) {
    REGISTRAR_MEDICIONES("Registrar mediciones", "Ingresar lecturas de temperatura y humedad"),
    ATENDER_ALERTAS("Atender alertas", "Confirmar la acción realizada ante una alerta"),
    GESTIONAR_GALPONES("Gestionar galpones", "Crear y editar galpones"),
    ELIMINAR_GALPONES("Eliminar galpones", "Eliminar galpones y su historial"),
    GESTIONAR_USUARIOS("Administrar usuarios y roles", "Crear usuarios, asignar roles y definir permisos");

    companion object {
        /** Convierte los codigos que llegan del backend ignorando los desconocidos. */
        fun desdeCodigos(codigos: Collection<String>?): Set<Permiso> =
            codigos.orEmpty().mapNotNull { codigo -> entries.firstOrNull { it.name == codigo.trim() } }.toSet()

        fun desdeTexto(texto: String?): Set<Permiso> =
            desdeCodigos(texto?.split(",")?.filter { it.isNotBlank() })

        fun aTexto(permisos: Set<Permiso>): String = permisos.map { it.name }.sorted().joinToString(",")
    }
}
