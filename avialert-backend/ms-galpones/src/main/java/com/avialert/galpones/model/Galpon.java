package com.avialert.galpones.model;

import jakarta.persistence.*;

/** Entidad JPA: Hibernate crea la tabla "galpones" en Supabase (PostgreSQL). */
@Entity
@Table(name = "galpones")
public class Galpon {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 30)
    private String nombre;

    @Column(nullable = false, length = 60)
    private String granja;

    private double temperatura;
    private double humedad;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private EstadoGalpon estado;

    @Column(name = "foto_uri", length = 500)
    private String fotoUri;

    private Double latitud;
    private Double longitud;

    /** Direccion legible obtenida con Geocoder en la app (ej: "Av. Vicuna Mackenna 1234, Melipilla"). */
    @Column(length = 200)
    private String direccion;

    /** Epoch en milisegundos (mismo formato que usa la app movil). */
    @Column(name = "ultima_actualizacion")
    private long ultimaActualizacion;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getGranja() { return granja; }
    public void setGranja(String granja) { this.granja = granja; }
    public double getTemperatura() { return temperatura; }
    public void setTemperatura(double temperatura) { this.temperatura = temperatura; }
    public double getHumedad() { return humedad; }
    public void setHumedad(double humedad) { this.humedad = humedad; }
    public EstadoGalpon getEstado() { return estado; }
    public void setEstado(EstadoGalpon estado) { this.estado = estado; }
    public String getFotoUri() { return fotoUri; }
    public void setFotoUri(String fotoUri) { this.fotoUri = fotoUri; }
    public Double getLatitud() { return latitud; }
    public void setLatitud(Double latitud) { this.latitud = latitud; }
    public Double getLongitud() { return longitud; }
    public void setLongitud(Double longitud) { this.longitud = longitud; }
    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }
    public long getUltimaActualizacion() { return ultimaActualizacion; }
    public void setUltimaActualizacion(long ultimaActualizacion) { this.ultimaActualizacion = ultimaActualizacion; }
}
