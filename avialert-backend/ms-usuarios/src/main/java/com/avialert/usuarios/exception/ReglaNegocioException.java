package com.avialert.usuarios.exception;

import org.springframework.http.HttpStatus;

/** Regla de negocio no cumplida (400). */
public class ReglaNegocioException extends ApiException {

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }

    @Override
    public HttpStatus status() {
        return HttpStatus.BAD_REQUEST;
    }
}
