package com.avialert.usuarios.dto;

import com.avialert.usuarios.model.Usuario;

/** Lo que el backend devuelve de un usuario: nunca incluye el hash ni el token. */
public record UsuarioResponse(
        Long id,
        String nombre,
        String email,
        String telefono,
        boolean activo,
        long creadoEn,
        RolResponse rol
) {
    public static UsuarioResponse de(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getNombre(), u.getEmail(), u.getTelefono(),
                u.isActivo(), u.getCreadoEn(), RolResponse.de(u.getRol(), 0));
    }
}
