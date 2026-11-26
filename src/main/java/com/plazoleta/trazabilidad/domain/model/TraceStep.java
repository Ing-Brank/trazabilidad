package com.plazoleta.trazabilidad.domain.model;

import java.time.LocalDateTime;

/** Tiempo que el pedido estuvo en un estado. durationSeconds es null si es el estado actual o final. */
public record TraceStep(String status, LocalDateTime enteredAt, Long durationSeconds) {
}
