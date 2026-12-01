package com.avialert.alertas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Cuerpo de POST /api/alertas (lo envia ms-galpones). */
public record AlertaRequest(
        @NotNull(message = "El galpón es obligatorio") Long galponId,
        @NotBlank @Size(max = 30) String galponNombre,
        @NotBlank @Pattern(regexp = "ADVERTENCIA|CRITICO", message = "Severidad inválida") String severidad,
        @NotBlank @Size(max = 200) String mensaje,
        Long fechaHora
) { }
