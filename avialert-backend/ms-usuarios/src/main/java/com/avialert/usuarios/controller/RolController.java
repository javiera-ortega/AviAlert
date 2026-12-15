package com.avialert.usuarios.controller;

import com.avialert.usuarios.dto.PermisoResponse;
import com.avialert.usuarios.dto.RolRequest;
import com.avialert.usuarios.dto.RolResponse;
import com.avialert.usuarios.model.Permiso;
import com.avialert.usuarios.service.AuthService;
import com.avialert.usuarios.service.RolService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Roles y permisos.
 *  GET    /api/roles              lista (cualquier usuario con sesion)
 *  GET    /api/roles/permisos     catalogo de permisos disponibles
 *  GET    /api/roles/{id}         detalle
 *  --- solo con permiso GESTIONAR_USUARIOS ---
 *  POST   /api/roles              crear rol con sus permisos
 *  PUT    /api/roles/{id}         editar nombre, descripcion y permisos
 *  DELETE /api/roles/{id}         eliminar (no si es del sistema o tiene usuarios)
 */
@RestController
@RequestMapping("/api/roles")
public class RolController {

    private static final String AUTH = "Authorization";

    private final AuthService auth;
    private final RolService service;

    public RolController(AuthService auth, RolService service) {
        this.auth = auth;
        this.service = service;
    }

    @GetMapping
    public List<RolResponse> listar(@RequestHeader(value = AUTH, required = false) String authorization) {
        auth.autenticar(authorization);
        return service.listar();
    }

    @GetMapping("/permisos")
    public List<PermisoResponse> permisos(@RequestHeader(value = AUTH, required = false) String authorization) {
        auth.autenticar(authorization);
        return service.permisos();
    }

    @GetMapping("/{id}")
    public RolResponse obtener(@RequestHeader(value = AUTH, required = false) String authorization,
                               @PathVariable Long id) {
        auth.autenticar(authorization);
        return service.obtener(id);
    }

    @PostMapping
    public ResponseEntity<RolResponse> crear(@RequestHeader(value = AUTH, required = false) String authorization,
                                             @Valid @RequestBody RolRequest req) {
        auth.exigirPermiso(authorization, Permiso.GESTIONAR_USUARIOS);
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(req));
    }

    @PutMapping("/{id}")
    public RolResponse actualizar(@RequestHeader(value = AUTH, required = false) String authorization,
                                  @PathVariable Long id,
                                  @Valid @RequestBody RolRequest req) {
        auth.exigirPermiso(authorization, Permiso.GESTIONAR_USUARIOS);
        return service.actualizar(id, req);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@RequestHeader(value = AUTH, required = false) String authorization,
                                         @PathVariable Long id) {
        auth.exigirPermiso(authorization, Permiso.GESTIONAR_USUARIOS);
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
