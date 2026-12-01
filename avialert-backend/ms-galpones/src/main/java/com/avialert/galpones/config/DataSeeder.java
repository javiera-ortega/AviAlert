package com.avialert.galpones.config;

import com.avialert.galpones.dto.GalponRequest;
import com.avialert.galpones.repository.GalponRepository;
import com.avialert.galpones.service.GalponService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/** La primera vez (tabla vacia) carga 3 galpones de ejemplo para la demostracion. */
@Component
public class DataSeeder implements CommandLineRunner {

    private final GalponRepository repo;
    private final GalponService service;

    public DataSeeder(GalponRepository repo, GalponService service) {
        this.repo = repo;
        this.service = service;
    }

    @Override
    public void run(String... args) {
        if (repo.count() > 0) return;
        // Coordenadas de ejemplo (zona de Melipilla) para que la API de clima tenga ubicacion
        service.crear(new GalponRequest("Galpón 1", "Granja Los Aromos", 24.5, 62.0, null, -33.6891, -71.2153, "Melipilla, Región Metropolitana"));
        service.crear(new GalponRequest("Galpón 2", "Granja Los Aromos", 29.8, 70.0, null, -33.6900, -71.2100, "Melipilla, Región Metropolitana"));
        service.crear(new GalponRequest("Galpón 3", "Granja Los Aromos", 33.4, 75.0, null, -33.6875, -71.2200, "Melipilla, Región Metropolitana"));
    }
}
