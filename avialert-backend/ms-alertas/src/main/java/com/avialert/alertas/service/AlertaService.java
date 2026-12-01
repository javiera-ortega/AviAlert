package com.avialert.alertas.service;

import com.avialert.alertas.dto.AlertaRequest;
import com.avialert.alertas.exception.RecursoNoEncontradoException;
import com.avialert.alertas.model.Alerta;
import com.avialert.alertas.repository.AlertaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AlertaService {

    private final AlertaRepository repo;

    public AlertaService(AlertaRepository repo) {
        this.repo = repo;
    }

    /** atendida = null devuelve todas; true/false filtra. */
    public List<Alerta> listar(Boolean atendida) {
        return atendida == null
                ? repo.findAllByOrderByFechaHoraDesc()
                : repo.findByAtendidaOrderByFechaHoraDesc(atendida);
    }

    public Alerta obtener(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Alerta " + id + " no existe"));
    }

    @Transactional
    public Alerta crear(AlertaRequest req) {
        Alerta a = new Alerta();
        a.setGalponId(req.galponId());
        a.setGalponNombre(req.galponNombre());
        a.setSeveridad(req.severidad());
        a.setMensaje(req.mensaje());
        a.setFechaHora(req.fechaHora() != null ? req.fechaHora() : System.currentTimeMillis());
        a.setAtendida(false);
        return repo.save(a);
    }

    /** Marca la alerta como atendida guardando la accion realizada. */
    @Transactional
    public Alerta atender(Long id, String observacion) {
        Alerta a = obtener(id);
        if (a.isAtendida()) {
            throw new IllegalStateException("La alerta ya fue atendida");
        }
        a.setAtendida(true);
        a.setObservacion(observacion.trim());
        return repo.save(a);
    }

    @Transactional
    public void eliminar(Long id) {
        repo.delete(obtener(id));
    }

    @Transactional
    public void eliminarPorGalpon(Long galponId) {
        repo.deleteByGalponId(galponId);
    }
}
