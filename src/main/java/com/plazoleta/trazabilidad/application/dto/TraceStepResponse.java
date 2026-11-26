package com.plazoleta.trazabilidad.application.dto;

import java.time.LocalDateTime;

public record TraceStepResponse(
        String status,
        LocalDateTime enteredAt,
        Long durationSeconds,
        String durationText) {
}
