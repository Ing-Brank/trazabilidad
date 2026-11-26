package com.plazoleta.trazabilidad.application.dto;

import java.util.List;

public record OrderTraceResponse(
        Long orderId,
        Long restaurantId,
        String currentStatus,
        List<TraceStepResponse> steps,
        Long totalSeconds,
        String totalText) {
}
