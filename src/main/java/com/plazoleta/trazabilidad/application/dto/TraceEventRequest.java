package com.plazoleta.trazabilidad.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record TraceEventRequest(
        @NotNull(message = "El id del pedido es obligatorio")
        Long orderId,

        @NotNull(message = "El id del cliente es obligatorio")
        Long clientId,

        @NotNull(message = "El id del restaurante es obligatorio")
        Long restaurantId,

        Long ownerId,

        Long employeeId,

        String previousStatus,

        @NotBlank(message = "El nuevo estado es obligatorio")
        String newStatus) {
}
