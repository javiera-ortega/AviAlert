package com.avialert.usuarios.service;

import com.avialert.usuarios.model.Permiso;
import com.avialert.usuarios.model.Rol;
import com.avialert.usuarios.model.Usuario;

import java.util.EnumSet;

/** Objetos de prueba reutilizables. */
final class Fabrica {

    private Fabrica() { }

    static Rol rol(long id, String codigo, EnumSet<Permiso> permisos, boolean sistema) {
        Rol r = new Rol();
        r.setId(id);
        r.setCodigo(codigo);
        r.setNombre(codigo);
        r.setPermisosSet(permisos);
        r.setSistema(sistema);
        return r;
    }

    static Rol operario() { return rol(1, Rol.OPERARIO, EnumSet.of(Permiso.REGISTRAR_MEDICIONES), true); }

    static Rol admin() { return rol(4, Rol.ADMINISTRADOR, EnumSet.allOf(Permiso.class), true); }

    static Usuario usuario(long id, String email, String hash, Rol rol) {
        Usuario u = new Usuario();
        u.setId(id);
        u.setNombre("Usuario " + id);
        u.setEmail(email);
        u.setPasswordHash(hash);
        u.setRol(rol);
        u.setActivo(true);
        return u;
    }
}
