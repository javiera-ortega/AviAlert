package com.avialert.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RolPermisoTest {

    @Test
    fun `cada rol base tiene privilegios distintos`() {
        // Operario: solo registra mediciones
        assertTrue(Rol.OPERARIO.puedeRegistrarMediciones)
        assertFalse(Rol.OPERARIO.puedeAtenderAlertas)
        // Supervisor: atiende alertas y gestiona galpones, pero no elimina
        assertTrue(Rol.SUPERVISOR.puedeAtenderAlertas)
        assertFalse(Rol.SUPERVISOR.puedeEliminarGalpones)
        // Jefatura: elimina galpones, pero no administra usuarios
        assertTrue(Rol.JEFATURA.puedeEliminarGalpones)
        assertFalse(Rol.JEFATURA.esAdministrador)
        // Administrador: todo
        assertTrue(Rol.ADMINISTRADOR.esAdministrador)
        assertEquals(Permiso.entries.toSet(), Rol.ADMINISTRADOR.permisos)
        assertEquals(4, Rol.BASE.map { it.permisos }.distinct().size)
    }

    @Test
    fun `un rol nuevo funciona solo por sus permisos`() {
        val veterinario = Rol(codigo = "VETERINARIO", etiqueta = "Veterinario", permisos = setOf(Permiso.ATENDER_ALERTAS))
        assertTrue(veterinario.puedeAtenderAlertas)
        assertFalse(veterinario.puedeRegistrarMediciones)
        assertFalse(veterinario.esAdministrador)
    }

    @Test
    fun `codigo del rol sin tildes ni espacios`() {
        assertEquals("JEFE_DE_TURNO", Rol.codigoDesde("  Jefe de turno "))
        assertEquals("TECNICO_VETERINARIO", Rol.codigoDesde("Técnico/veterinario"))
        assertEquals("", Rol.codigoDesde("!!!"))
    }

    @Test
    fun `permisos se convierten desde y hacia texto ignorando desconocidos`() {
        val permisos = Permiso.desdeTexto("ATENDER_ALERTAS, VOLAR,REGISTRAR_MEDICIONES,")
        assertEquals(setOf(Permiso.ATENDER_ALERTAS, Permiso.REGISTRAR_MEDICIONES), permisos)
        assertEquals("ATENDER_ALERTAS,REGISTRAR_MEDICIONES", Permiso.aTexto(permisos))
        assertTrue(Permiso.desdeTexto(null).isEmpty())
        assertTrue(Permiso.desdeCodigos(null).isEmpty())
    }

    @Test
    fun `iniciales del usuario para el avatar`() {
        assertEquals("AP", Usuario(1, "ana  pérez soto", "a@a.cl", Rol.OPERARIO).iniciales)
        assertEquals("L", Usuario(1, "Luis", "a@a.cl", Rol.OPERARIO).iniciales)
    }
}
