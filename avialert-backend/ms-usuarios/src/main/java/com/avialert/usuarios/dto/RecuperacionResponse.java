package com.avialert.usuarios.dto;

/** codigoDemo solo viene con valor cuando avialert.recuperacion.modo-demo=true. */
public record RecuperacionResponse(String mensaje, String codigoDemo) { }
