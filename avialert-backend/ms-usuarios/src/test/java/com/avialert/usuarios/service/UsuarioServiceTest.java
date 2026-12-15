package com.avialert.usuarios.service;

import com.avialert.usuarios.dto.CambioPasswordRequest;
import com.avialert.usuarios.dto.PerfilRequest;
import com.avialert.usuarios.dto.UsuarioAdminRequest;
import com.avialert.usuarios.dto.UsuarioResponse;
import com.avialert.usuarios.exception.ConflictoException;
import com.avialert.usuarios.exception.ReglaNegocioException;
import com.avialert.usuarios.model.Usuario;
import com.avialert.usuarios.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class UsuarioServiceTest {

    private final PasswordEncoder encoder = new BCryptPasswordEncoder(4);
    private UsuarioRepository usuarios;
    private RolService roles;
    private UsuarioService service;
    private Usuario admin;

    @BeforeEach
    void setUp() {
        usuarios = mock(UsuarioRepository.class);
        roles = mock(RolService.class);
        service = new UsuarioService(usuarios, roles, encoder);
        when(usuarios.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));
        when(roles.obtenerEntidad(1L)).thenReturn(Fabrica.operario());
        when(roles.obtenerEntidad(4L)).thenReturn(Fabrica.admin());
        admin = Fabrica.usuario(10, "admin@avialert.cl", encoder.encode("Admin1234"), Fabrica.admin());
    }

    @Test
    void adminCreaUsuarioConRol() {
        UsuarioResponse r = service.crear(new UsuarioAdminRequest("Pedro Soto", "Pedro@AviAlert.cl",
                "+56 9 1234 5678", "Clave1234", 1L, null));
        assertEquals("pedro@avialert.cl", r.email());
        assertEquals("+56912345678", r.telefono());
        assertTrue(r.activo());
    }

    @Test
    void crearSinPasswordOConCorreoRepetidoFalla() {
        assertThrows(ReglaNegocioException.class, () -> service.crear(
                new UsuarioAdminRequest("Pedro", "p@avialert.cl", null, "", 1L, true)));
        when(usuarios.existsByEmailIgnoreCase("p@avialert.cl")).thenReturn(true);
        assertThrows(ConflictoException.class, () -> service.crear(
                new UsuarioAdminRequest("Pedro", "p@avialert.cl", null, "Clave1234", 1L, true)));
    }

    @Test
    void adminNoPuedeDesactivarseNiQuitarseElRolNiEliminarse() {
        when(usuarios.findById(10L)).thenReturn(Optional.of(admin));
        when(usuarios.findByEmailIgnoreCase("admin@avialert.cl")).thenReturn(Optional.of(admin));

        assertThrows(ReglaNegocioException.class, () -> service.actualizar(10L,
                new UsuarioAdminRequest("Admin", "admin@avialert.cl", null, null, 4L, false), admin));
        assertThrows(ReglaNegocioException.class, () -> service.actualizar(10L,
                new UsuarioAdminRequest("Admin", "admin@avialert.cl", null, null, 1L, true), admin));
        assertThrows(ReglaNegocioException.class, () -> service.eliminar(10L, admin));
    }

    @Test
    void desactivarOtroUsuarioCierraSuSesion() {
        Usuario otro = Fabrica.usuario(2, "op@avialert.cl", "hash", Fabrica.operario());
        otro.setTokenSesion("token");
        when(usuarios.findById(2L)).thenReturn(Optional.of(otro));
        when(usuarios.findByEmailIgnoreCase("op@avialert.cl")).thenReturn(Optional.of(otro));

        UsuarioResponse r = service.actualizar(2L,
                new UsuarioAdminRequest("Operario", "op@avialert.cl", "", "", 1L, false), admin);

        assertFalse(r.activo());
        assertNull(otro.getTokenSesion());
    }

    @Test
    void listarFiltraPorTextoYRol() {
        Usuario a = Fabrica.usuario(1, "ana@avialert.cl", "h", Fabrica.operario());
        a.setNombre("Ana Pérez");
        when(usuarios.findAllByOrderByNombreAsc()).thenReturn(List.of(a, admin));

        assertEquals(1, service.listar("ana", null).size());
        assertEquals(1, service.listar(null, 4L).size());
        assertEquals(2, service.listar("  ", null).size());
    }

    @Test
    void perfilNoPuedeUsarCorreoDeOtro() {
        Usuario yo = Fabrica.usuario(2, "op@avialert.cl", "h", Fabrica.operario());
        when(usuarios.findById(2L)).thenReturn(Optional.of(yo));
        when(usuarios.findByEmailIgnoreCase("admin@avialert.cl")).thenReturn(Optional.of(admin));

        assertThrows(ConflictoException.class,
                () -> service.actualizarPerfil(yo, new PerfilRequest("Op", "admin@avialert.cl", null)));
    }

    @Test
    void cambiarPasswordExigeLaActualYQueSeaDistinta() {
        when(usuarios.findById(10L)).thenReturn(Optional.of(admin));

        assertThrows(ReglaNegocioException.class,
                () -> service.cambiarPassword(admin, new CambioPasswordRequest("Mala1234", "Nueva1234")));
        assertThrows(ReglaNegocioException.class,
                () -> service.cambiarPassword(admin, new CambioPasswordRequest("Admin1234", "Admin1234")));

        service.cambiarPassword(admin, new CambioPasswordRequest("Admin1234", "Nueva1234"));
        assertTrue(encoder.matches("Nueva1234", admin.getPasswordHash()));
    }
}
