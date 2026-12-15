package com.avialert.usuarios.controller;

import com.avialert.usuarios.dto.*;
import com.avialert.usuarios.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Endpoints publicos de autenticacion de ms-usuarios (puerto 8083).
 *  POST /api/auth/registro      crea cuenta (rol OPERARIO) y devuelve token
 *  POST /api/auth/login         devuelve token + usuario
 *  POST /api/auth/recuperar     genera codigo de 6 digitos
 *  POST /api/auth/restablecer   cambia la contraseña con el codigo
 *  POST /api/auth/logout        invalida el token actual
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService auth;

    public AuthController(AuthService auth) {
        this.auth = auth;
    }

    @PostMapping("/registro")
    public ResponseEntity<SesionResponse> registrar(@Valid @RequestBody RegistroRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(auth.registrar(req));
    }

    @PostMapping("/login")
    public SesionResponse login(@Valid @RequestBody LoginRequest req) {
        return auth.login(req);
    }

    @PostMapping("/recuperar")
    public RecuperacionResponse recuperar(@Valid @RequestBody RecuperarRequest req) {
        return auth.solicitarRecuperacion(req);
    }

    @PostMapping("/restablecer")
    public Map<String, String> restablecer(@Valid @RequestBody RestablecerRequest req) {
        auth.restablecer(req);
        return Map.of("mensaje", "Contraseña actualizada. Ya puedes iniciar sesión.");
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@RequestHeader(value = "Authorization", required = false) String authorization) {
        auth.logout(auth.autenticar(authorization));
        return ResponseEntity.noContent().build();
    }
}
