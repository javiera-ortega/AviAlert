package com.avialert.usuarios.exception;

import org.springframework.http.HttpStatus;

/** Recurso que no existe (404). */
public class RecursoNoEncontradoException extends ApiException {

    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }

    @Override
    public HttpStatus status() {
        return HttpStatus.NOT_FOUND;
    }
}
