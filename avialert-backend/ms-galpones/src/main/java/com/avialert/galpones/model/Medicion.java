package com.avialert.galpones.model;

import jakarta.persistence.*;

/** Entidad JPA: cada lectura de temperatura y humedad de un galpon (tabla "mediciones"). */
@Entity
@Table(name = "mediciones", indexes = @Index(name = "idx_medicion_galpon", columnList = "galpon_id"))
public class Medicion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "galpon_id", nullable = false)
    private Long galponId;

    private double temperatura;
    private double humedad;

    @Column(name = "fecha_hora")
    private long fechaHora;

    public Medicion() { }

    public Medicion(Long galponId, double temperatura, double humedad, long fechaHora) {
        this.galponId = galponId;
        this.temperatura = temperatura;
        this.humedad = humedad;
        this.fechaHora = fechaHora;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getGalponId() { return galponId; }
    public void setGalponId(Long galponId) { this.galponId = galponId; }
    public double getTemperatura() { return temperatura; }
    public void setTemperatura(double temperatura) { this.temperatura = temperatura; }
    public double getHumedad() { return humedad; }
    public void setHumedad(double humedad) { this.humedad = humedad; }
    public long getFechaHora() { return fechaHora; }
    public void setFechaHora(long fechaHora) { this.fechaHora = fechaHora; }
}
