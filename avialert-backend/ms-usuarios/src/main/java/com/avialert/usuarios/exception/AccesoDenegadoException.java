package com.avialert.usuarios.exception;

import org.springframework.http.HttpStatus;

/** El usuario no tiene el permiso necesario (403). */
public class AccesoDenegadoException extends ApiException {

    public AccesoDenegadoException(String mensaje) {
        super(mensaje);
    }

    @Override
    public HttpStatus status() {
        return HttpStatus.FORBIDDEN;
    }
}
