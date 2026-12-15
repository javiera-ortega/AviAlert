package com.avialert.usuarios.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

/** POST y PUT /api/roles (solo administrador). El codigo se genera a partir del nombre. */
public record RolRequest(
        @NotBlank(message = "El nombre es obligatorio") @Size(min = 3, max = 30, message = "Entre 3 y 30 caracteres") String nombre,
        @Size(max = 120, message = "Máximo 120 caracteres") String descripcion,
        @NotEmpty(message = "Selecciona al menos un permiso") List<String> permisos
) { }
