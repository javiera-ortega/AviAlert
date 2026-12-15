package com.avialert.usuarios.model;

/**
 * Acciones que un rol puede tener habilitadas. Los roles guardan una lista de estos codigos,
 * asi el administrador puede crear roles nuevos combinando permisos sin tocar el codigo.
 */
public enum Permiso {
    REGISTRAR_MEDICIONES("Registrar mediciones", "Ingresar lecturas de temperatura y humedad"),
    ATENDER_ALERTAS("Atender alertas", "Confirmar la acción realizada ante una alerta"),
    GESTIONAR_GALPONES("Gestionar galpones", "Crear y editar galpones"),
    ELIMINAR_GALPONES("Eliminar galpones", "Eliminar galpones y su historial"),
    GESTIONAR_USUARIOS("Administrar usuarios y roles", "Crear usuarios, asignar roles y definir permisos");

    private final String etiqueta;
    private final String descripcion;

    Permiso(String etiqueta, String descripcion) {
        this.etiqueta = etiqueta;
        this.descripcion = descripcion;
    }

    public String getEtiqueta() { return etiqueta; }
    public String getDescripcion() { return descripcion; }
}
