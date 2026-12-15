package com.avialert.usuarios.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * POST y PUT /api/usuarios (solo administrador).
 * password es obligatoria al crear; al editar, si viene vacia se mantiene la actual.
 */
public record UsuarioAdminRequest(
        @NotBlank(message = "El nombre es obligatorio") @Size(min = 3, max = 40, message = "Entre 3 y 40 caracteres") String nombre,
        @NotBlank(message = "El correo es obligatorio") @Email(message = "Correo inválido") String email,
        @Pattern(regexp = Requests.REGEX_TELEFONO, message = Requests.MSG_TELEFONO) String telefono,
        @Pattern(regexp = "^$|" + Requests.REGEX_PASSWORD, message = Requests.MSG_PASSWORD) String password,
        @NotNull(message = "Selecciona un rol") Long rolId,
        Boolean activo
) { }
