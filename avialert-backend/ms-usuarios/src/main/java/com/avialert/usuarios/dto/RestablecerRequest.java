package com.avialert.usuarios.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record RestablecerRequest(
        @NotBlank @Email(message = "Correo inválido") String email,
        @NotBlank @Pattern(regexp = "^\\d{6}$", message = "El código tiene 6 dígitos") String codigo,
        @NotBlank @Pattern(regexp = Requests.REGEX_PASSWORD, message = Requests.MSG_PASSWORD) String nuevaPassword
) { }
