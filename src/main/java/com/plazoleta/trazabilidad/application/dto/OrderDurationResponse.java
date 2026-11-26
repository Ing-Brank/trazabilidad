package com.plazoleta.trazabilidad.application.dto;

public record OrderDurationResponse(
        Long orderId,
        long totalSeconds,
        String totalText,
        boolean slowerThanAverage) {
}
