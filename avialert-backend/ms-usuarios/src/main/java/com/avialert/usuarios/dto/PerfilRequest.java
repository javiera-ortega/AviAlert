package com.avialert.usuarios.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** PUT /api/usuarios/me: el propio usuario edita sus datos (no puede cambiar su rol). */
public record PerfilRequest(
        @NotBlank(message = "El nombre es obligatorio") @Size(min = 3, max = 40, message = "Entre 3 y 40 caracteres") String nombre,
        @NotBlank(message = "El correo es obligatorio") @Email(message = "Correo inválido") String email,
        @Pattern(regexp = Requests.REGEX_TELEFONO, message = Requests.MSG_TELEFONO) String telefono
) { }
