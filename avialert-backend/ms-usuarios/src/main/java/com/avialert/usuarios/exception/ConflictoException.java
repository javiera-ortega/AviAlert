package com.avialert.usuarios.exception;

import org.springframework.http.HttpStatus;

/** Dato duplicado o en uso (409). */
public class ConflictoException extends ApiException {

    public ConflictoException(String mensaje) {
        super(mensaje);
    }

    @Override
    public HttpStatus status() {
        return HttpStatus.CONFLICT;
    }
}
