package com.avialert.galpones.client;

import com.avialert.galpones.dto.AlertaRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/**
 * Comunicacion entre microservicios: ms-galpones llama por HTTP a ms-alertas.
 * Si ms-alertas no responde, la medicion igual se guarda (solo se registra un aviso en el log).
 */
@Component
public class AlertasClient {

    private static final Logger log = LoggerFactory.getLogger(AlertasClient.class);
    private final RestClient restClient;

    public AlertasClient(@Value("${alertas.url}") String alertasUrl) {
        this.restClient = RestClient.builder().baseUrl(alertasUrl).build();
    }

    public void crearAlerta(AlertaRequest alerta) {
        try {
            restClient.post().uri("/api/alertas").body(alerta).retrieve().toBodilessEntity();
        } catch (Exception e) {
            log.warn("No se pudo crear la alerta en ms-alertas: {}", e.getMessage());
        }
    }

    public void eliminarAlertasDeGalpon(Long galponId) {
        try {
            restClient.delete().uri("/api/alertas/galpon/{id}", galponId).retrieve().toBodilessEntity();
        } catch (Exception e) {
            log.warn("No se pudieron eliminar las alertas del galpón {}: {}", galponId, e.getMessage());
        }
    }
}
