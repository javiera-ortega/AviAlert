package com.avialert.usuarios.controller;

import com.avialert.usuarios.dto.CambioPasswordRequest;
import com.avialert.usuarios.dto.PerfilRequest;
import com.avialert.usuarios.dto.UsuarioAdminRequest;
import com.avialert.usuarios.dto.UsuarioResponse;
import com.avialert.usuarios.model.Permiso;
import com.avialert.usuarios.model.Usuario;
import com.avialert.usuarios.service.AuthService;
import com.avialert.usuarios.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Usuarios. Todas las rutas requieren el header "Authorization: Bearer <token>".
 *  GET    /api/usuarios/me            perfil propio
 *  PUT    /api/usuarios/me            editar perfil propio
 *  PUT    /api/usuarios/me/password   cambiar contraseña propia
 *  --- solo con permiso GESTIONAR_USUARIOS (administrador) ---
 *  GET    /api/usuarios?q=&rolId=     listar / buscar / filtrar
 *  GET    /api/usuarios/{id}          detalle
 *  POST   /api/usuarios               crear usuario con rol
 *  PUT    /api/usuarios/{id}          editar datos, rol y estado activo
 *  DELETE /api/usuarios/{id}          eliminar
 */
@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private static final String AUTH = "Authorization";

    private final AuthService auth;
    private final UsuarioService service;

    public UsuarioController(AuthService auth, UsuarioService service) {
        this.auth = auth;
        this.service = service;
    }

    // ---------- Perfil propio ----------

    @GetMapping("/me")
    public UsuarioResponse yo(@RequestHeader(value = AUTH, required = false) String authorization) {
        return UsuarioResponse.de(auth.autenticar(authorization));
    }

    @PutMapping("/me")
    public UsuarioResponse actualizarPerfil(@RequestHeader(value = AUTH, required = false) String authorization,
                                            @Valid @RequestBody PerfilRequest req) {
        return service.actualizarPerfil(auth.autenticar(authorization), req);
    }

    @PutMapping("/me/password")
    public Map<String, String> cambiarPassword(@RequestHeader(value = AUTH, required = false) String authorization,
                                               @Valid @RequestBody CambioPasswordRequest req) {
        service.cambiarPassword(auth.autenticar(authorization), req);
        return Map.of("mensaje", "Contraseña actualizada");
    }

    // ---------- Administracion ----------

    @GetMapping
    public List<UsuarioResponse> listar(@RequestHeader(value = AUTH, required = false) String authorization,
                                        @RequestParam(required = false) String q,
                                        @RequestParam(required = false) Long rolId) {
        auth.exigirPermiso(authorization, Permiso.GESTIONAR_USUARIOS);
        return service.listar(q, rolId);
    }

    @GetMapping("/{id}")
    public UsuarioResponse obtener(@RequestHeader(value = AUTH, required = false) String authorization,
                                   @PathVariable Long id) {
        auth.exigirPermiso(authorization, Permiso.GESTIONAR_USUARIOS);
        return UsuarioResponse.de(service.obtener(id));
    }

    @PostMapping
    public ResponseEntity<UsuarioResponse> crear(@RequestHeader(value = AUTH, required = false) String authorization,
                                                 @Valid @RequestBody UsuarioAdminRequest req) {
        auth.exigirPermiso(authorization, Permiso.GESTIONAR_USUARIOS);
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(req));
    }

    @PutMapping("/{id}")
    public UsuarioResponse actualizar(@RequestHeader(value = AUTH, required = false) String authorization,
                                      @PathVariable Long id,
                                      @Valid @RequestBody UsuarioAdminRequest req) {
        Usuario admin = auth.exigirPermiso(authorization, Permiso.GESTIONAR_USUARIOS);
        return service.actualizar(id, req, admin);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@RequestHeader(value = AUTH, required = false) String authorization,
                                         @PathVariable Long id) {
        Usuario admin = auth.exigirPermiso(authorization, Permiso.GESTIONAR_USUARIOS);
        service.eliminar(id, admin);
        return ResponseEntity.noContent().build();
    }
}
