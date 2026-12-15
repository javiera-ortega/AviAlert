package com.avialert.usuarios.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Registro publico: siempre crea la cuenta con el rol OPERARIO. */
public record RegistroRequest(
        @NotBlank(message = "El nombre es obligatorio") @Size(min = 3, max = 40, message = "Entre 3 y 40 caracteres") String nombre,
        @NotBlank(message = "El correo es obligatorio") @Email(message = "Correo inválido") String email,
        @NotBlank @Pattern(regexp = Requests.REGEX_PASSWORD, message = Requests.MSG_PASSWORD) String password
) { }
