package com.plazoleta.trazabilidad.domain.model;

public record OrderDuration(Long orderId, long totalSeconds, boolean slowerThanAverage) {
}
