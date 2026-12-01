package com.avialert.alertas.model;

import jakarta.persistence.*;

/** Entidad JPA: tabla "alertas" en Supabase. */
@Entity
@Table(name = "alertas", indexes = @Index(name = "idx_alerta_galpon", columnList = "galpon_id"))
public class Alerta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "galpon_id", nullable = false)
    private Long galponId;

    @Column(name = "galpon_nombre", nullable = false, length = 30)
    private String galponNombre;

    /** ADVERTENCIA o CRITICO */
    @Column(nullable = false, length = 15)
    private String severidad;

    @Column(nullable = false, length = 200)
    private String mensaje;

    @Column(name = "fecha_hora")
    private long fechaHora;

    private boolean atendida = false;

    @Column(length = 200)
    private String observacion;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getGalponId() { return galponId; }
    public void setGalponId(Long galponId) { this.galponId = galponId; }
    public String getGalponNombre() { return galponNombre; }
    public void setGalponNombre(String galponNombre) { this.galponNombre = galponNombre; }
    public String getSeveridad() { return severidad; }
    public void setSeveridad(String severidad) { this.severidad = severidad; }
    public String getMensaje() { return mensaje; }
    public void setMensaje(String mensaje) { this.mensaje = mensaje; }
    public long getFechaHora() { return fechaHora; }
    public void setFechaHora(long fechaHora) { this.fechaHora = fechaHora; }
    public boolean isAtendida() { return atendida; }
    public void setAtendida(boolean atendida) { this.atendida = atendida; }
    public String getObservacion() { return observacion; }
    public void setObservacion(String observacion) { this.observacion = observacion; }
}
