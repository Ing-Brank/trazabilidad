package com.plazoleta.trazabilidad.domain.model;

import java.util.List;

/** totalSeconds solo tiene valor cuando el pedido fue ENTREGADO. */
public record OrderTrace(
        Long orderId,
        Long restaurantId,
        String currentStatus,
        List<TraceStep> steps,
        Long totalSeconds) {
}
