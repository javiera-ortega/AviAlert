package com.avialert.alertas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Cuerpo de PUT /api/alertas/{id}/atender: la observacion es obligatoria (igual que en la app). */
public record AtenderRequest(
        @NotBlank(message = "Describe la acción realizada")
        @Size(min = 10, max = 200, message = "La observación debe tener entre 10 y 200 caracteres")
        String observacion
) { }
