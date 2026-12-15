package com.avialert.usuarios.exception;

import org.springframework.http.HttpStatus;

/**
 * Clase base (abstracta) de los errores de negocio. Cada subclase define su propio codigo HTTP
 * (polimorfismo): el GlobalExceptionHandler solo llama a status() sin saber de que tipo es.
 */
public abstract class ApiException extends RuntimeException {

    protected ApiException(String mensaje) {
        super(mensaje);
    }

    public abstract HttpStatus status();
}
