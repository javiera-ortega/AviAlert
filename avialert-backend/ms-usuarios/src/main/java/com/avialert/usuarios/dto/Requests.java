package com.avialert.usuarios.dto;

/**
 * Cuerpos de las peticiones (records = clases inmutables).
 * Las validaciones de Bean Validation se repiten en el servidor aunque la app ya valide:
 * el backend nunca confia en el cliente.
 */
public final class Requests {

    private Requests() { }

    public static final String REGEX_PASSWORD = "^(?=.*[A-Z])(?=.*\\d).{8,}$";
    public static final String MSG_PASSWORD = "Mínimo 8 caracteres, con una mayúscula y un número";
    public static final String REGEX_TELEFONO = "^$|^(\\+?56)?\\s?9\\s?\\d{4}\\s?\\d{4}$";
    public static final String MSG_TELEFONO = "Formato: +56 9 1234 5678";
}
