package com.plazoleta.trazabilidad.infrastructure.security;

/** Usuario autenticado extraído del JWT. */
public record AuthUser(Long id, String email) {
}
