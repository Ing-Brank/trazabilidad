package com.plazoleta.trazabilidad.domain.model;

import java.util.List;

public record RestaurantDurationReport(
        Long restaurantId,
        int finishedOrders,
        Long averageSeconds,
        List<OrderDuration> orders) {
}
