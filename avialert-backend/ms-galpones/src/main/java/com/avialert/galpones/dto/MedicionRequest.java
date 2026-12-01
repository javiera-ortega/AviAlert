package com.avialert.galpones.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

/** Cuerpo de POST /api/galpones/{id}/mediciones. */
public record MedicionRequest(
        @NotNull(message = "La temperatura es obligatoria")
        @DecimalMin(value = "-10.0", message = "Temperatura fuera de rango")
        @DecimalMax(value = "60.0", message = "Temperatura fuera de rango")
        Double temperatura,

        @NotNull(message = "La humedad es obligatoria")
        @DecimalMin(value = "0.0", message = "Humedad fuera de rango")
        @DecimalMax(value = "100.0", message = "Humedad fuera de rango")
        Double humedad
) { }
