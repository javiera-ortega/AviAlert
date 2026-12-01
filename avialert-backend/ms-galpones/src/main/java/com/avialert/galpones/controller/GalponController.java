package com.avialert.galpones.controller;

import com.avialert.galpones.dto.GalponRequest;
import com.avialert.galpones.dto.MedicionRequest;
import com.avialert.galpones.model.Galpon;
import com.avialert.galpones.model.Medicion;
import com.avialert.galpones.service.GalponService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Endpoints REST de ms-galpones (puerto 8081).
 *  GET    /api/galpones                    lista
 *  GET    /api/galpones/{id}               detalle
 *  POST   /api/galpones                    crear
 *  PUT    /api/galpones/{id}               actualizar
 *  DELETE /api/galpones/{id}               eliminar
 *  GET    /api/galpones/{id}/mediciones    historial
 *  POST   /api/galpones/{id}/mediciones    registrar medicion
 */
@RestController
@RequestMapping("/api/galpones")
public class GalponController {

    private final GalponService service;

    public GalponController(GalponService service) {
        this.service = service;
    }

    @GetMapping
    public List<Galpon> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public Galpon obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @PostMapping
    public ResponseEntity<Galpon> crear(@Valid @RequestBody GalponRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(req));
    }

    @PutMapping("/{id}")
    public Galpon actualizar(@PathVariable Long id, @Valid @RequestBody GalponRequest req) {
        return service.actualizar(id, req);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/mediciones")
    public List<Medicion> mediciones(@PathVariable Long id) {
        return service.listarMediciones(id);
    }

    @PostMapping("/{id}/mediciones")
    public ResponseEntity<Medicion> registrarMedicion(@PathVariable Long id, @Valid @RequestBody MedicionRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.registrarMedicion(id, req));
    }
}
