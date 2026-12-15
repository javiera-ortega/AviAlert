package com.avialert.usuarios.dto;

/** Respuesta de login y registro: token para el header "Authorization: Bearer ..." + datos del usuario. */
public record SesionResponse(String token, UsuarioResponse usuario) { }
