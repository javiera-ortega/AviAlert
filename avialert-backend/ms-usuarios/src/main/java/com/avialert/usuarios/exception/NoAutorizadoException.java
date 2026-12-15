package com.avialert.usuarios.exception;

import org.springframework.http.HttpStatus;

/** Credenciales o token invalidos (401). */
public class NoAutorizadoException extends ApiException {

    public NoAutorizadoException(String mensaje) {
        super(mensaje);
    }

    @Override
    public HttpStatus status() {
        return HttpStatus.UNAUTHORIZED;
    }
}
