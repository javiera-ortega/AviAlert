package com.avialert.usuarios.service;

import com.avialert.usuarios.dto.RolRequest;
import com.avialert.usuarios.dto.RolResponse;
import com.avialert.usuarios.exception.ConflictoException;
import com.avialert.usuarios.exception.ReglaNegocioException;
import com.avialert.usuarios.model.Permiso;
import com.avialert.usuarios.model.Rol;
import com.avialert.usuarios.repository.RolRepository;
import com.avialert.usuarios.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.EnumSet;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class RolServiceTest {

    private RolRepository roles;
    private UsuarioRepository usuarios;
    private RolService service;

    @BeforeEach
    void setUp() {
        roles = mock(RolRepository.class);
        usuarios = mock(UsuarioRepository.class);
        service = new RolService(roles, usuarios);
        when(roles.save(any(Rol.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void generarCodigoQuitaTildesYEspacios() {
        assertEquals("JEFE_DE_TURNO", RolService.generarCodigo("  Jefe de turno "));
        assertEquals("VETERINARIO_A", RolService.generarCodigo("Veterinario/a"));
        assertEquals("TECNICO", RolService.generarCodigo("Técnico"));
    }

    @Test
    void crearRolConPermisos() {
        when(roles.existsByCodigo("VETERINARIO")).thenReturn(false);

        RolResponse r = service.crear(new RolRequest("Veterinario", "Revisa la salud de las aves",
                List.of("REGISTRAR_MEDICIONES", "ATENDER_ALERTAS")));

        assertEquals("VETERINARIO", r.codigo());
        assertFalse(r.sistema());
        assertEquals(2, r.permisos().size());
    }

    @Test
    void permisoDesconocidoYNombreRepetidoFallan() {
        assertThrows(ReglaNegocioException.class,
                () -> service.crear(new RolRequest("Nuevo", null, List.of("VOLAR"))));
        when(roles.existsByCodigo("SUPERVISOR")).thenReturn(true);
        assertThrows(ConflictoException.class,
                () -> service.crear(new RolRequest("Supervisor", null, List.of("ATENDER_ALERTAS"))));
    }

    @Test
    void administradorNoPuedePerderGestionDeUsuarios() {
        when(roles.findById(4L)).thenReturn(Optional.of(Fabrica.admin()));
        assertThrows(ReglaNegocioException.class,
                () -> service.actualizar(4L, new RolRequest("Administrador", null, List.of("ATENDER_ALERTAS"))));
    }

    @Test
    void noSeEliminaRolDelSistemaNiRolConUsuarios() {
        when(roles.findById(1L)).thenReturn(Optional.of(Fabrica.operario()));
        assertThrows(ReglaNegocioException.class, () -> service.eliminar(1L));

        Rol propio = Fabrica.rol(9, "VETERINARIO", EnumSet.of(Permiso.ATENDER_ALERTAS), false);
        when(roles.findById(9L)).thenReturn(Optional.of(propio));
        when(usuarios.countByRolId(9L)).thenReturn(2L);
        assertThrows(ConflictoException.class, () -> service.eliminar(9L));

        when(usuarios.countByRolId(9L)).thenReturn(0L);
        service.eliminar(9L);
        verify(roles).delete(propio);
    }
}
