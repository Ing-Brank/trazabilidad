package com.plazoleta.trazabilidad.domain.model;

import java.time.LocalDateTime;

/** Un cambio de estado de un pedido. */
public record TraceEvent(
        String id,
        Long orderId,
        Long clientId,
        Long restaurantId,
        Long ownerId,
        Long employeeId,
        String previousStatus,
        String newStatus,
        LocalDateTime createdAt) {

    public TraceEvent withCreatedAt(LocalDateTime time) {
        return new TraceEvent(id, orderId, clientId, restaurantId, ownerId, employeeId,
                previousStatus, newStatus, time);
    }
}
