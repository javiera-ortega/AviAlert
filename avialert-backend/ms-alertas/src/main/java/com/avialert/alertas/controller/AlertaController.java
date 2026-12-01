package com.avialert.alertas.controller;

import com.avialert.alertas.dto.AlertaRequest;
import com.avialert.alertas.dto.AtenderRequest;
import com.avialert.alertas.model.Alerta;
import com.avialert.alertas.service.AlertaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Endpoints REST de ms-alertas (puerto 8082).
 *  GET    /api/alertas?atendida=false   lista (filtro opcional)
 *  GET    /api/alertas/{id}             detalle
 *  POST   /api/alertas                  crear (lo usa ms-galpones)
 *  PUT    /api/alertas/{id}/atender     marcar como atendida con observacion
 *  DELETE /api/alertas/{id}             eliminar
 *  DELETE /api/alertas/galpon/{id}      eliminar las alertas de un galpon (lo usa ms-galpones)
 */
@RestController
@RequestMapping("/api/alertas")
public class AlertaController {

    private final AlertaService service;

    public AlertaController(AlertaService service) {
        this.service = service;
    }

    @GetMapping
    public List<Alerta> listar(@RequestParam(required = false) Boolean atendida) {
        return service.listar(atendida);
    }

    @GetMapping("/{id}")
    public Alerta obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @PostMapping
    public ResponseEntity<Alerta> crear(@Valid @RequestBody AlertaRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(req));
    }

    @PutMapping("/{id}/atender")
    public Alerta atender(@PathVariable Long id, @Valid @RequestBody AtenderRequest req) {
        return service.atender(id, req.observacion());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/galpon/{galponId}")
    public ResponseEntity<Void> eliminarPorGalpon(@PathVariable Long galponId) {
        service.eliminarPorGalpon(galponId);
        return ResponseEntity.noContent().build();
    }
}
