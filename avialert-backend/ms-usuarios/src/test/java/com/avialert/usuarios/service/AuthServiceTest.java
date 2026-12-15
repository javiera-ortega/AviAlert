package com.avialert.usuarios.service;

import com.avialert.usuarios.dto.*;
import com.avialert.usuarios.exception.AccesoDenegadoException;
import com.avialert.usuarios.exception.ConflictoException;
import com.avialert.usuarios.exception.NoAutorizadoException;
import com.avialert.usuarios.exception.ReglaNegocioException;
import com.avialert.usuarios.model.Permiso;
import com.avialert.usuarios.model.Rol;
import com.avialert.usuarios.model.Usuario;
import com.avialert.usuarios.repository.RolRepository;
import com.avialert.usuarios.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AuthServiceTest {

    // BCrypt real con costo bajo para que las pruebas sean rapidas
    private final PasswordEncoder encoder = new BCryptPasswordEncoder(4);
    private UsuarioRepository usuarios;
    private RolRepository roles;
    private AuthService service;

    @BeforeEach
    void setUp() {
        usuarios = mock(UsuarioRepository.class);
        roles = mock(RolRepository.class);
        service = new AuthService(usuarios, roles, encoder, 15, true);
        when(usuarios.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void registroCreaOperarioConHashYToken() {
        when(usuarios.existsByEmailIgnoreCase("ana@avialert.cl")).thenReturn(false);
        when(roles.findByCodigo(Rol.OPERARIO)).thenReturn(Optional.of(Fabrica.operario()));

        SesionResponse r = service.registrar(new RegistroRequest(" Ana ", " Ana@AviAlert.cl ", "Clave1234"));

        assertEquals("ana@avialert.cl", r.usuario().email());
        assertEquals(Rol.OPERARIO, r.usuario().rol().codigo());
        assertNotNull(r.token());
        verify(usuarios).save(argThat((Usuario u) -> !u.getPasswordHash().equals("Clave1234")
                && encoder.matches("Clave1234", u.getPasswordHash())));
    }

    @Test
    void registroConCorreoRepetidoEsConflicto() {
        when(usuarios.existsByEmailIgnoreCase("ana@avialert.cl")).thenReturn(true);
        assertThrows(ConflictoException.class,
                () -> service.registrar(new RegistroRequest("Ana", "ana@avialert.cl", "Clave1234")));
    }

    @Test
    void loginCorrectoGeneraTokenNuevo() {
        Usuario u = Fabrica.usuario(1, "ana@avialert.cl", encoder.encode("Clave1234"), Fabrica.operario());
        u.setTokenSesion("viejo");
        when(usuarios.findByEmailIgnoreCase("ana@avialert.cl")).thenReturn(Optional.of(u));

        SesionResponse r = service.login(new LoginRequest("ana@avialert.cl", "Clave1234"));

        assertNotEquals("viejo", r.token());
        assertEquals(48, r.token().length());
    }

    @Test
    void loginConClaveIncorrectaEs401() {
        Usuario u = Fabrica.usuario(1, "ana@avialert.cl", encoder.encode("Clave1234"), Fabrica.operario());
        when(usuarios.findByEmailIgnoreCase("ana@avialert.cl")).thenReturn(Optional.of(u));
        assertThrows(NoAutorizadoException.class, () -> service.login(new LoginRequest("ana@avialert.cl", "Otra1234")));
    }

    @Test
    void usuarioDesactivadoNoPuedeEntrar() {
        Usuario u = Fabrica.usuario(1, "ana@avialert.cl", encoder.encode("Clave1234"), Fabrica.operario());
        u.setActivo(false);
        when(usuarios.findByEmailIgnoreCase("ana@avialert.cl")).thenReturn(Optional.of(u));
        assertThrows(AccesoDenegadoException.class, () -> service.login(new LoginRequest("ana@avialert.cl", "Clave1234")));
    }

    @Test
    void recuperacionDevuelveCodigoDemoYRestablecerCambiaLaClave() {
        Usuario u = Fabrica.usuario(1, "ana@avialert.cl", encoder.encode("Clave1234"), Fabrica.operario());
        when(usuarios.findByEmailIgnoreCase("ana@avialert.cl")).thenReturn(Optional.of(u));

        RecuperacionResponse r = service.solicitarRecuperacion(new RecuperarRequest("ana@avialert.cl"));
        assertNotNull(r.codigoDemo());
        assertEquals(6, r.codigoDemo().length());

        service.restablecer(new RestablecerRequest("ana@avialert.cl", r.codigoDemo(), "Nueva1234"));

        assertTrue(encoder.matches("Nueva1234", u.getPasswordHash()));
        assertNull(u.getCodigoRecuperacionHash());
        assertNull(u.getTokenSesion());
    }

    @Test
    void correoInexistenteNoRevelaNadaEnLaRecuperacion() {
        when(usuarios.findByEmailIgnoreCase("nadie@avialert.cl")).thenReturn(Optional.empty());
        RecuperacionResponse r = service.solicitarRecuperacion(new RecuperarRequest("nadie@avialert.cl"));
        assertEquals(AuthService.MENSAJE_RECUPERACION, r.mensaje());
        assertNull(r.codigoDemo());
    }

    @Test
    void codigoIncorrectoSumaIntentoYCodigoVencidoFalla() {
        Usuario u = Fabrica.usuario(1, "ana@avialert.cl", encoder.encode("Clave1234"), Fabrica.operario());
        u.setCodigoRecuperacionHash(encoder.encode("123456"));
        u.setCodigoRecuperacionExpira(System.currentTimeMillis() + 60_000);
        when(usuarios.findByEmailIgnoreCase("ana@avialert.cl")).thenReturn(Optional.of(u));

        assertThrows(ReglaNegocioException.class,
                () -> service.restablecer(new RestablecerRequest("ana@avialert.cl", "000000", "Nueva1234")));
        assertEquals(1, u.getIntentosRecuperacion());

        u.setCodigoRecuperacionExpira(System.currentTimeMillis() - 1);
        assertThrows(ReglaNegocioException.class,
                () -> service.restablecer(new RestablecerRequest("ana@avialert.cl", "123456", "Nueva1234")));
    }

    @Test
    void exigirPermisoValidaTokenYRol() {
        Usuario operario = Fabrica.usuario(1, "op@avialert.cl", "x", Fabrica.operario());
        when(usuarios.findByTokenSesion("tok")).thenReturn(Optional.of(operario));

        assertThrows(NoAutorizadoException.class, () -> service.autenticar(null));
        assertThrows(NoAutorizadoException.class, () -> service.autenticar("Bearer otro"));
        assertEquals(operario, service.autenticar("Bearer tok"));
        assertThrows(AccesoDenegadoException.class, () -> service.exigirPermiso("Bearer tok", Permiso.GESTIONAR_USUARIOS));
    }
}
