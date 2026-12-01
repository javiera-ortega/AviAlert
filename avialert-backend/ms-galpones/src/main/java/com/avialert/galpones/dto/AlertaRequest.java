package com.avialert.galpones.dto;

/** Lo que ms-galpones envia a ms-alertas cuando una medicion supera el umbral. */
public record AlertaRequest(
        Long galponId,
        String galponNombre,
        String severidad,
        String mensaje,
        long fechaHora
) { }
