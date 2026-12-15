package com.avialert.usuarios.model;

import jakarta.persistence.*;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.Set;
import java.util.stream.Collectors;

/** Entidad JPA: tabla "roles" en Supabase. */
@Entity
@Table(name = "roles")
public class Rol {

    /** Codigos de los 4 roles base que crea el DataSeeder. */
    public static final String OPERARIO = "OPERARIO";
    public static final String SUPERVISOR = "SUPERVISOR";
    public static final String JEFATURA = "JEFATURA";
    public static final String ADMINISTRADOR = "ADMINISTRADOR";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Identificador estable en MAYUSCULAS (ej: SUPERVISOR). */
    @Column(nullable = false, unique = true, length = 30)
    private String codigo;

    @Column(nullable = false, length = 30)
    private String nombre;

    @Column(length = 120)
    private String descripcion;

    /** Permisos separados por coma (ej: "REGISTRAR_MEDICIONES,ATENDER_ALERTAS"). */
    @Column(nullable = false, length = 300)
    private String permisos = "";

    /** Los roles del sistema no se pueden eliminar. */
    @Column(nullable = false)
    private boolean sistema = false;

    // ---------- Logica de permisos ----------

    public Set<Permiso> getPermisosSet() {
        if (permisos == null || permisos.isBlank()) return EnumSet.noneOf(Permiso.class);
        return Arrays.stream(permisos.split(","))
                .map(String::trim)
                .filter(p -> !p.isEmpty())
                .map(Permiso::valueOf)
                .collect(Collectors.toCollection(() -> EnumSet.noneOf(Permiso.class)));
    }

    public void setPermisosSet(Set<Permiso> set) {
        this.permisos = set.stream().map(Enum::name).sorted().collect(Collectors.joining(","));
    }

    public boolean tiene(Permiso permiso) {
        return getPermisosSet().contains(permiso);
    }

    // ---------- Getters / setters ----------

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public String getPermisos() { return permisos; }
    public void setPermisos(String permisos) { this.permisos = permisos; }
    public boolean isSistema() { return sistema; }
    public void setSistema(boolean sistema) { this.sistema = sistema; }
}
