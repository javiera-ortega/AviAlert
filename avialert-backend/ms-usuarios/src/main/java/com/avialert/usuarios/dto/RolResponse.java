package com.avialert.usuarios.dto;

import com.avialert.usuarios.model.Rol;

import java.util.List;

public record RolResponse(
        Long id,
        String codigo,
        String nombre,
        String descripcion,
        List<String> permisos,
        boolean sistema,
        long cantidadUsuarios
) {
    public static RolResponse de(Rol rol, long cantidadUsuarios) {
        List<String> permisos = rol.getPermisosSet().stream().map(Enum::name).toList();
        return new RolResponse(rol.getId(), rol.getCodigo(), rol.getNombre(), rol.getDescripcion(),
                permisos, rol.isSistema(), cantidadUsuarios);
    }
}
