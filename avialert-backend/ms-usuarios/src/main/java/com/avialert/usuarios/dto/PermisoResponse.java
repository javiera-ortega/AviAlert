package com.avialert.usuarios.dto;

import com.avialert.usuarios.model.Permiso;

public record PermisoResponse(String codigo, String etiqueta, String descripcion) {
    public static PermisoResponse de(Permiso p) {
        return new PermisoResponse(p.name(), p.getEtiqueta(), p.getDescripcion());
    }
}
