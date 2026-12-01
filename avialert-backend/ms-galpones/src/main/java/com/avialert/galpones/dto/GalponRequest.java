package com.avialert.galpones.dto;

import jakarta.validation.constraints.*;

/** Cuerpo de POST/PUT /api/galpones. Las validaciones replican las del formulario de la app. */
public record GalponRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(min = 3, max = 30, message = "El nombre debe tener entre 3 y 30 caracteres")
        String nombre,

        @NotBlank(message = "La granja es obligatoria")
        @Size(min = 3, max = 60, message = "La granja debe tener entre 3 y 60 caracteres")
        String granja,

        @DecimalMin(value = "-10.0", message = "Temperatura fuera de rango")
        @DecimalMax(value = "60.0", message = "Temperatura fuera de rango")
        Double temperatura,

        @DecimalMin(value = "0.0", message = "Humedad fuera de rango")
        @DecimalMax(value = "100.0", message = "Humedad fuera de rango")
        Double humedad,

        String fotoUri,
        Double latitud,
        Double longitud,

        @Size(max = 200, message = "La dirección no puede superar los 200 caracteres")
        String direccion
) { }
