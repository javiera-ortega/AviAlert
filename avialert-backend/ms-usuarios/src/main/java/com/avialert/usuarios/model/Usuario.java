package com.avialert.usuarios.model;

import jakarta.persistence.*;

/** Entidad JPA: tabla "usuarios" en Supabase. La contraseña se guarda solo como hash BCrypt. */
@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 40)
    private String nombre;

    @Column(nullable = false, unique = true, length = 120)
    private String email;

    @Column(length = 20)
    private String telefono;

    @Column(name = "password_hash", nullable = false, length = 100)
    private String passwordHash;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "rol_id", nullable = false)
    private Rol rol;

    @Column(nullable = false)
    private boolean activo = true;

    @Column(name = "creado_en")
    private long creadoEn;

    /** Token de la sesion actual (se genera en cada login). */
    @Column(name = "token_sesion", unique = true, length = 64)
    private String tokenSesion;

    /** Codigo de recuperacion de contraseña (hash BCrypt) y su vencimiento. */
    @Column(name = "codigo_recuperacion_hash", length = 100)
    private String codigoRecuperacionHash;

    @Column(name = "codigo_recuperacion_expira")
    private Long codigoRecuperacionExpira;

    @Column(name = "intentos_recuperacion")
    private int intentosRecuperacion = 0;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public Rol getRol() { return rol; }
    public void setRol(Rol rol) { this.rol = rol; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
    public long getCreadoEn() { return creadoEn; }
    public void setCreadoEn(long creadoEn) { this.creadoEn = creadoEn; }
    public String getTokenSesion() { return tokenSesion; }
    public void setTokenSesion(String tokenSesion) { this.tokenSesion = tokenSesion; }
    public String getCodigoRecuperacionHash() { return codigoRecuperacionHash; }
    public void setCodigoRecuperacionHash(String h) { this.codigoRecuperacionHash = h; }
    public Long getCodigoRecuperacionExpira() { return codigoRecuperacionExpira; }
    public void setCodigoRecuperacionExpira(Long e) { this.codigoRecuperacionExpira = e; }
    public int getIntentosRecuperacion() { return intentosRecuperacion; }
    public void setIntentosRecuperacion(int i) { this.intentosRecuperacion = i; }
}
