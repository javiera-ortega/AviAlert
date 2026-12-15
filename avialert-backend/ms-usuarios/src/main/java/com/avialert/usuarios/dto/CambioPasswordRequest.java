package com.avialert.usuarios.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record CambioPasswordRequest(
        @NotBlank(message = "Ingresa tu contraseña actual") String passwordActual,
        @NotBlank @Pattern(regexp = Requests.REGEX_PASSWORD, message = Requests.MSG_PASSWORD) String nuevaPassword
) { }
