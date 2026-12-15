package com.avialert.usuarios.config;

import com.avialert.usuarios.model.Permiso;
import com.avialert.usuarios.model.Rol;
import com.avialert.usuarios.model.Usuario;
import com.avialert.usuarios.repository.RolRepository;
import com.avialert.usuarios.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.EnumSet;

import static com.avialert.usuarios.model.Permiso.*;

/**
 * Crea los 4 roles base si faltan y, la primera vez (tabla vacia), un usuario por rol
 * para la demostracion. Contraseñas de ejemplo en el README.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private final RolRepository roles;
    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;

    public DataSeeder(RolRepository roles, UsuarioRepository usuarios, PasswordEncoder encoder) {
        this.roles = roles;
        this.usuarios = usuarios;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        Rol operario = asegurarRol(Rol.OPERARIO, "Operario",
                "Revisa galpones y registra mediciones", EnumSet.of(REGISTRAR_MEDICIONES));
        Rol supervisor = asegurarRol(Rol.SUPERVISOR, "Supervisor",
                "Gestiona galpones y atiende alertas", EnumSet.of(REGISTRAR_MEDICIONES, ATENDER_ALERTAS, GESTIONAR_GALPONES));
        Rol jefatura = asegurarRol(Rol.JEFATURA, "Jefatura",
                "Control total de galpones, incluida su eliminación",
                EnumSet.of(REGISTRAR_MEDICIONES, ATENDER_ALERTAS, GESTIONAR_GALPONES, ELIMINAR_GALPONES));
        Rol admin = asegurarRol(Rol.ADMINISTRADOR, "Administrador",
                "Administra usuarios, roles y permisos", EnumSet.allOf(Permiso.class));

        if (usuarios.count() > 0) return;
        crearUsuario("Administrador AviAlert", "admin@avialert.cl", "Admin1234", admin);
        crearUsuario("Javiera Jefatura", "jefatura@avialert.cl", "Clave1234", jefatura);
        crearUsuario("Sofía Supervisora", "supervisor@avialert.cl", "Clave1234", supervisor);
        crearUsuario("Luis Operario", "operario@avialert.cl", "Clave1234", operario);
    }

    private Rol asegurarRol(String codigo, String nombre, String descripcion, EnumSet<Permiso> permisos) {
        return roles.findByCodigo(codigo).orElseGet(() -> {
            Rol r = new Rol();
            r.setCodigo(codigo);
            r.setNombre(nombre);
            r.setDescripcion(descripcion);
            r.setPermisosSet(permisos);
            r.setSistema(true);
            return roles.save(r);
        });
    }

    private void crearUsuario(String nombre, String email, String password, Rol rol) {
        Usuario u = new Usuario();
        u.setNombre(nombre);
        u.setEmail(email);
        u.setPasswordHash(encoder.encode(password));
        u.setRol(rol);
        u.setActivo(true);
        u.setCreadoEn(System.currentTimeMillis());
        usuarios.save(u);
    }
}
