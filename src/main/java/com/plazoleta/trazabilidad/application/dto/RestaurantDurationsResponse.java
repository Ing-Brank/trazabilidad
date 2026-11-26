package com.plazoleta.trazabilidad.application.dto;

import java.util.List;

public record RestaurantDurationsResponse(
        Long restaurantId,
        int finishedOrders,
        Long averageSeconds,
        String averageText,
        List<OrderDurationResponse> orders) {
}
