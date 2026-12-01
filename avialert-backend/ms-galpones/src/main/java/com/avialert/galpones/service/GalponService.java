package com.avialert.galpones.service;

import com.avialert.galpones.client.AlertasClient;
import com.avialert.galpones.dto.AlertaRequest;
import com.avialert.galpones.dto.GalponRequest;
import com.avialert.galpones.dto.MedicionRequest;
import com.avialert.galpones.exception.RecursoNoEncontradoException;
import com.avialert.galpones.model.EstadoGalpon;
import com.avialert.galpones.model.Galpon;
import com.avialert.galpones.model.Medicion;
import com.avialert.galpones.repository.GalponRepository;
import com.avialert.galpones.repository.MedicionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

/** Logica de negocio de galpones y mediciones. El controller solo delega aqui. */
@Service
public class GalponService {

    private final GalponRepository galpones;
    private final MedicionRepository mediciones;
    private final AlertasClient alertasClient;

    public GalponService(GalponRepository galpones, MedicionRepository mediciones, AlertasClient alertasClient) {
        this.galpones = galpones;
        this.mediciones = mediciones;
        this.alertasClient = alertasClient;
    }

    public List<Galpon> listar() {
        return galpones.findAllByOrderByNombreAsc();
    }

    public Galpon obtener(Long id) {
        return galpones.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Galpón " + id + " no existe"));
    }

    /** Crea el galpon, registra su primera medicion y genera alerta si la temperatura lo exige. */
    @Transactional
    public Galpon crear(GalponRequest req) {
        double temp = req.temperatura() != null ? req.temperatura() : 0.0;
        double hum = req.humedad() != null ? req.humedad() : 0.0;
        long ahora = System.currentTimeMillis();

        Galpon g = new Galpon();
        g.setNombre(req.nombre().trim());
        g.setGranja(req.granja().trim());
        g.setTemperatura(temp);
        g.setHumedad(hum);
        g.setEstado(EstadoGalpon.desdeTemperatura(temp));
        g.setFotoUri(req.fotoUri());
        g.setLatitud(req.latitud());
        g.setLongitud(req.longitud());
        g.setDireccion(req.direccion());
        g.setUltimaActualizacion(ahora);
        Galpon guardado = galpones.save(g);

        mediciones.save(new Medicion(guardado.getId(), temp, hum, ahora));
        generarAlertaSiCorresponde(guardado, ahora);
        return guardado;
    }

    /** Actualiza datos descriptivos. La temperatura solo cambia registrando una medicion. */
    @Transactional
    public Galpon actualizar(Long id, GalponRequest req) {
        Galpon g = obtener(id);
        g.setNombre(req.nombre().trim());
        g.setGranja(req.granja().trim());
        g.setFotoUri(req.fotoUri());
        g.setLatitud(req.latitud());
        g.setLongitud(req.longitud());
        g.setDireccion(req.direccion());
        g.setUltimaActualizacion(System.currentTimeMillis());
        return galpones.save(g);
    }

    @Transactional
    public void eliminar(Long id) {
        Galpon g = obtener(id);
        mediciones.deleteByGalponId(g.getId());
        galpones.delete(g);
        alertasClient.eliminarAlertasDeGalpon(g.getId());
    }

    public List<Medicion> listarMediciones(Long galponId) {
        obtener(galponId); // 404 si el galpon no existe
        return mediciones.findByGalponIdOrderByFechaHoraDesc(galponId);
    }

    /** Guarda la medicion, recalcula el estado del galpon y avisa a ms-alertas si corresponde. */
    @Transactional
    public Medicion registrarMedicion(Long galponId, MedicionRequest req) {
        Galpon g = obtener(galponId);
        long ahora = System.currentTimeMillis();

        Medicion m = mediciones.save(new Medicion(galponId, req.temperatura(), req.humedad(), ahora));

        g.setTemperatura(req.temperatura());
        g.setHumedad(req.humedad());
        g.setEstado(EstadoGalpon.desdeTemperatura(req.temperatura()));
        g.setUltimaActualizacion(ahora);
        galpones.save(g);

        generarAlertaSiCorresponde(g, ahora);
        return m;
    }

    void generarAlertaSiCorresponde(Galpon g, long fechaHora) {
        if (g.getEstado() == EstadoGalpon.NORMAL) return;
        String temp = String.format(Locale.US, "%.1f", g.getTemperatura());
        String mensaje = g.getEstado() == EstadoGalpon.CRITICO
                ? "Temperatura crítica: " + temp + " °C (límite " + EstadoGalpon.UMBRAL_CRITICO + " °C)"
                : "Temperatura elevada: " + temp + " °C (advertencia desde " + EstadoGalpon.UMBRAL_ADVERTENCIA + " °C)";
        alertasClient.crearAlerta(new AlertaRequest(g.getId(), g.getNombre(), g.getEstado().name(), mensaje, fechaHora));
    }
}
