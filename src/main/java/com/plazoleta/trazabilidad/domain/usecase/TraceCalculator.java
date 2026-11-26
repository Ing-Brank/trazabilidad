package com.plazoleta.trazabilidad.domain.usecase;

import com.plazoleta.trazabilidad.domain.model.OrderDuration;
import com.plazoleta.trazabilidad.domain.model.OrderTrace;
import com.plazoleta.trazabilidad.domain.model.RestaurantDurationReport;
import com.plazoleta.trazabilidad.domain.model.TraceEvent;
import com.plazoleta.trazabilidad.domain.model.TraceStep;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Lógica pura de cálculo de tiempos, sin dependencias externas. */
final class TraceCalculator {

    private static final String DELIVERED = "ENTREGADO";

    private TraceCalculator() {
    }

    /** Construye el historial de UN pedido a partir de sus eventos. */
    static OrderTrace buildOrderTrace(List<TraceEvent> events) {
        List<TraceEvent> sorted = events.stream()
                .sorted(Comparator.comparing(TraceEvent::createdAt))
                .toList();

        List<TraceStep> steps = new ArrayList<>();
        for (int i = 0; i < sorted.size(); i++) {
            TraceEvent current = sorted.get(i);
            Long duration = null;
            if (i + 1 < sorted.size()) {
                duration = Duration.between(current.createdAt(), sorted.get(i + 1).createdAt()).getSeconds();
            }
            steps.add(new TraceStep(current.newStatus(), current.createdAt(), duration));
        }

        TraceEvent first = sorted.get(0);
        TraceEvent last = sorted.get(sorted.size() - 1);
        Long total = DELIVERED.equals(last.newStatus())
                ? Duration.between(first.createdAt(), last.createdAt()).getSeconds()
                : null;

        return new OrderTrace(first.orderId(), first.restaurantId(), last.newStatus(), steps, total);
    }

    /** Agrupa eventos por pedido y construye un historial por cada uno. */
    static List<OrderTrace> buildOrderTraces(List<TraceEvent> events) {
        Map<Long, List<TraceEvent>> byOrder = events.stream()
                .collect(Collectors.groupingBy(TraceEvent::orderId, LinkedHashMap::new, Collectors.toList()));
        return byOrder.values().stream()
                .map(TraceCalculator::buildOrderTrace)
                .sorted(Comparator.comparing(OrderTrace::orderId, Comparator.reverseOrder()))
                .toList();
    }

    /** Reporte del propietario: solo cuentan los pedidos ENTREGADOS. */
    static RestaurantDurationReport buildReport(Long restaurantId, List<TraceEvent> events) {
        List<OrderTrace> delivered = buildOrderTraces(events).stream()
                .filter(t -> t.totalSeconds() != null)
                .toList();

        if (delivered.isEmpty()) {
            return new RestaurantDurationReport(restaurantId, 0, null, List.of());
        }

        long average = delivered.stream().mapToLong(OrderTrace::totalSeconds).sum() / delivered.size();

        List<OrderDuration> orders = delivered.stream()
                .map(t -> new OrderDuration(t.orderId(), t.totalSeconds(), t.totalSeconds() > average))
                .sorted(Comparator.comparingLong(OrderDuration::totalSeconds).reversed())
                .toList();

        return new RestaurantDurationReport(restaurantId, delivered.size(), average, orders);
    }
}
