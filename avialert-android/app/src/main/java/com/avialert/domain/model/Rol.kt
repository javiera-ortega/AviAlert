package com.avialert.domain.model

import java.text.Normalizer
import java.util.Locale

/**
 * Rol de usuario. Viene del microservicio ms-usuarios (tabla "roles" en Supabase).
 * Los privilegios NO dependen del nombre del rol sino de sus permisos: por eso un rol nuevo
 * creado por el administrador funciona sin modificar la app.
 */
data class Rol(
    val id: Long = 0,
    val codigo: String,
    val etiqueta: String,
    val descripcion: String = "",
    val permisos: Set<Permiso> = emptySet(),
    val sistema: Boolean = false,
    val cantidadUsuarios: Int = 0
) {
    fun tiene(permiso: Permiso): Boolean = permiso in permisos

    // Reglas de negocio usadas por las pantallas
    val puedeRegistrarMediciones: Boolean get() = tiene(Permiso.REGISTRAR_MEDICIONES)
    val puedeAtenderAlertas: Boolean get() = tiene(Permiso.ATENDER_ALERTAS)
    val puedeGestionarGalpones: Boolean get() = tiene(Permiso.GESTIONAR_GALPONES)
    val puedeEliminarGalpones: Boolean get() = tiene(Permiso.ELIMINAR_GALPONES)
    val esAdministrador: Boolean get() = tiene(Permiso.GESTIONAR_USUARIOS)

    companion object {
        // Los 4 roles base (los mismos que crea el DataSeeder de ms-usuarios)
        val OPERARIO = Rol(
            1, "OPERARIO", "Operario", "Revisa galpones y registra mediciones",
            setOf(Permiso.REGISTRAR_MEDICIONES), sistema = true
        )
        val SUPERVISOR = Rol(
            2, "SUPERVISOR", "Supervisor", "Gestiona galpones y atiende alertas",
            setOf(Permiso.REGISTRAR_MEDICIONES, Permiso.ATENDER_ALERTAS, Permiso.GESTIONAR_GALPONES), sistema = true
        )
        val JEFATURA = Rol(
            3, "JEFATURA", "Jefatura", "Control total de galpones, incluida su eliminación",
            setOf(Permiso.REGISTRAR_MEDICIONES, Permiso.ATENDER_ALERTAS, Permiso.GESTIONAR_GALPONES, Permiso.ELIMINAR_GALPONES),
            sistema = true
        )
        val ADMINISTRADOR = Rol(
            4, "ADMINISTRADOR", "Administrador", "Administra usuarios, roles y permisos",
            Permiso.entries.toSet(), sistema = true
        )

        val BASE = listOf(OPERARIO, SUPERVISOR, JEFATURA, ADMINISTRADOR)

        /** "Jefe de turno" -> "JEFE_DE_TURNO" (igual que RolService.generarCodigo del backend). */
        fun codigoDesde(nombre: String): String {
            val sinTildes = Normalizer.normalize(nombre, Normalizer.Form.NFD).replace(Regex("\\p{M}"), "")
            return sinTildes.trim().uppercase(Locale.ROOT)
                .replace(Regex("[^A-Z0-9]+"), "_")
                .trim('_')
                .take(30)
        }
    }
}
