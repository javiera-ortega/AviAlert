package com.avialert.usuarios.service;

import com.avialert.usuarios.dto.CambioPasswordRequest;
import com.avialert.usuarios.dto.PerfilRequest;
import com.avialert.usuarios.dto.UsuarioAdminRequest;
import com.avialert.usuarios.dto.UsuarioResponse;
import com.avialert.usuarios.exception.ConflictoException;
import com.avialert.usuarios.exception.RecursoNoEncontradoException;
import com.avialert.usuarios.exception.ReglaNegocioException;
import com.avialert.usuarios.model.Permiso;
import com.avialert.usuarios.model.Rol;
import com.avialert.usuarios.model.Usuario;
import com.avialert.usuarios.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

/** CRUD de usuarios (administrador) y gestion del propio perfil. */
@Service
public class UsuarioService {

    private final UsuarioRepository usuarios;
    private final RolService rolService;
    private final PasswordEncoder encoder;

    public UsuarioService(UsuarioRepository usuarios, RolService rolService, PasswordEncoder encoder) {
        this.usuarios = usuarios;
        this.rolService = rolService;
        this.encoder = encoder;
    }

    /** q busca por nombre o correo; rolId filtra por rol. Ambos son opcionales. */
    public List<UsuarioResponse> listar(String q, Long rolId) {
        String filtro = q == null ? "" : q.trim().toLowerCase(Locale.ROOT);
        return usuarios.findAllByOrderByNombreAsc().stream()
                .filter(u -> rolId == null || u.getRol().getId().equals(rolId))
                .filter(u -> filtro.isEmpty()
                        || u.getNombre().toLowerCase(Locale.ROOT).contains(filtro)
                        || u.getEmail().contains(filtro))
                .map(UsuarioResponse::de)
                .toList();
    }

    public Usuario obtener(Long id) {
        return usuarios.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario " + id + " no existe"));
    }

    @Transactional
    public UsuarioResponse crear(UsuarioAdminRequest req) {
        if (req.password() == null || req.password().isBlank()) {
            throw new ReglaNegocioException("La contraseña es obligatoria al crear un usuario");
        }
        String email = AuthService.normalizarEmail(req.email());
        if (usuarios.existsByEmailIgnoreCase(email)) {
            throw new ConflictoException("Ya existe una cuenta con ese correo");
        }
        Usuario u = new Usuario();
        u.setNombre(req.nombre().trim());
        u.setEmail(email);
        u.setTelefono(limpiarTelefono(req.telefono()));
        u.setPasswordHash(encoder.encode(req.password()));
        u.setRol(rolService.obtenerEntidad(req.rolId()));
        u.setActivo(req.activo() == null || req.activo());
        u.setCreadoEn(System.currentTimeMillis());
        return UsuarioResponse.de(usuarios.save(u));
    }

    /** El administrador no puede desactivarse ni quitarse el permiso de administrar (evita quedar sin admin). */
    @Transactional
    public UsuarioResponse actualizar(Long id, UsuarioAdminRequest req, Usuario admin) {
        Usuario u = obtener(id);
        String email = AuthService.normalizarEmail(req.email());
        validarEmailDisponible(email, id);

        Rol nuevoRol = rolService.obtenerEntidad(req.rolId());
        boolean nuevoActivo = req.activo() == null ? u.isActivo() : req.activo();
        if (u.getId().equals(admin.getId())) {
            if (!nuevoActivo) {
                throw new ReglaNegocioException("No puedes desactivar tu propia cuenta");
            }
            if (!nuevoRol.tiene(Permiso.GESTIONAR_USUARIOS)) {
                throw new ReglaNegocioException("No puedes quitarte el rol de administrador");
            }
        }

        u.setNombre(req.nombre().trim());
        u.setEmail(email);
        u.setTelefono(limpiarTelefono(req.telefono()));
        u.setRol(nuevoRol);
        u.setActivo(nuevoActivo);
        if (req.password() != null && !req.password().isBlank()) {
            u.setPasswordHash(encoder.encode(req.password()));
            u.setTokenSesion(null);
        }
        if (!nuevoActivo) {
            u.setTokenSesion(null); // un usuario desactivado pierde su sesion de inmediato
        }
        return UsuarioResponse.de(usuarios.save(u));
    }

    @Transactional
    public void eliminar(Long id, Usuario admin) {
        if (id.equals(admin.getId())) {
            throw new ReglaNegocioException("No puedes eliminar tu propia cuenta");
        }
        usuarios.delete(obtener(id));
    }

    @Transactional
    public UsuarioResponse actualizarPerfil(Usuario yo, PerfilRequest req) {
        Usuario u = obtener(yo.getId());
        String email = AuthService.normalizarEmail(req.email());
        validarEmailDisponible(email, u.getId());
        u.setNombre(req.nombre().trim());
        u.setEmail(email);
        u.setTelefono(limpiarTelefono(req.telefono()));
        return UsuarioResponse.de(usuarios.save(u));
    }

    @Transactional
    public void cambiarPassword(Usuario yo, CambioPasswordRequest req) {
        Usuario u = obtener(yo.getId());
        if (!encoder.matches(req.passwordActual(), u.getPasswordHash())) {
            throw new ReglaNegocioException("La contraseña actual no es correcta");
        }
        if (encoder.matches(req.nuevaPassword(), u.getPasswordHash())) {
            throw new ReglaNegocioException("La nueva contraseña debe ser distinta a la actual");
        }
        u.setPasswordHash(encoder.encode(req.nuevaPassword()));
        usuarios.save(u);
    }

    private void validarEmailDisponible(String email, Long idPropio) {
        usuarios.findByEmailIgnoreCase(email)
                .filter(otro -> !otro.getId().equals(idPropio))
                .ifPresent(otro -> { throw new ConflictoException("Ya existe una cuenta con ese correo"); });
    }

    private String limpiarTelefono(String telefono) {
        return telefono == null || telefono.isBlank() ? null : telefono.replace(" ", "");
    }
}
