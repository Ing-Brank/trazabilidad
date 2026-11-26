package com.plazoleta.trazabilidad.domain.usecase;

import com.plazoleta.trazabilidad.domain.model.OrderTrace;
import com.plazoleta.trazabilidad.domain.model.RestaurantDurationReport;
import com.plazoleta.trazabilidad.domain.model.TraceEvent;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TraceCalculatorTest {

    private static final LocalDateTime BASE = LocalDateTime.of(2026, 11, 20, 12, 0, 0);

    private TraceEvent event(Long orderId, String status, long minutesAfterBase) {
        return new TraceEvent(null, orderId, 5L, 1L, 10L, null, null, status, BASE.plusMinutes(minutesAfterBase));
    }

    private List<TraceEvent> deliveredOrder(Long orderId, long totalMinutes) {
        return List.of(
                event(orderId, "PENDIENTE", 0),
                event(orderId, "EN_PREPARACION", 2),
                event(orderId, "LISTO", totalMinutes - 3),
                event(orderId, "ENTREGADO", totalMinutes));
    }

    @Test
    void buildOrderTrace_calculatesTimeInEachState() {
        OrderTrace trace = TraceCalculator.buildOrderTrace(deliveredOrder(1L, 15));

        assertEquals("ENTREGADO", trace.currentStatus());
        assertEquals(4, trace.steps().size());
        assertEquals(120L, trace.steps().get(0).durationSeconds());   // PENDIENTE: 2 min
        assertEquals(600L, trace.steps().get(1).durationSeconds());   // EN_PREPARACION: 10 min
        assertEquals(180L, trace.steps().get(2).durationSeconds());   // LISTO: 3 min
        assertNull(trace.steps().get(3).durationSeconds());           // estado final
        assertEquals(900L, trace.totalSeconds());                     // 15 min
    }

    @Test
    void buildOrderTrace_orderInProgress_hasNoTotal() {
        OrderTrace trace = TraceCalculator.buildOrderTrace(List.of(
                event(2L, "PENDIENTE", 0),
                event(2L, "EN_PREPARACION", 4)));

        assertEquals("EN_PREPARACION", trace.currentStatus());
        assertNull(trace.totalSeconds());
    }

    @Test
    void buildOrderTrace_cancelledOrder_hasNoTotal() {
        OrderTrace trace = TraceCalculator.buildOrderTrace(List.of(
                event(3L, "PENDIENTE", 0),
                event(3L, "CANCELADO", 1)));

        assertEquals("CANCELADO", trace.currentStatus());
        assertNull(trace.totalSeconds());
    }

    @Test
    void buildOrderTrace_sortsEventsByTime() {
        OrderTrace trace = TraceCalculator.buildOrderTrace(List.of(
                event(4L, "EN_PREPARACION", 2),
                event(4L, "PENDIENTE", 0)));

        assertEquals("PENDIENTE", trace.steps().get(0).status());
        assertEquals("EN_PREPARACION", trace.currentStatus());
    }

    @Test
    void buildReport_flagsOrdersSlowerThanAverage() {
        // pedido 1: 15 min (900 s), pedido 2: 3 min (180 s), pedido 3 cancelado (no cuenta)
        List<TraceEvent> all = new java.util.ArrayList<>(deliveredOrder(1L, 15));
        all.addAll(List.of(event(2L, "PENDIENTE", 0), event(2L, "ENTREGADO", 3)));
        all.addAll(List.of(event(3L, "PENDIENTE", 0), event(3L, "CANCELADO", 1)));

        RestaurantDurationReport report = TraceCalculator.buildReport(1L, all);

        assertEquals(2, report.finishedOrders());
        assertEquals(540L, report.averageSeconds());                  // (900 + 180) / 2
        assertEquals(1L, report.orders().get(0).orderId());           // el más lento primero
        assertTrue(report.orders().get(0).slowerThanAverage());
        assertFalse(report.orders().get(1).slowerThanAverage());
    }

    @Test
    void buildReport_noDeliveredOrders_returnsEmptyReport() {
        RestaurantDurationReport report = TraceCalculator.buildReport(1L,
                List.of(event(1L, "PENDIENTE", 0)));

        assertEquals(0, report.finishedOrders());
        assertNull(report.averageSeconds());
        assertTrue(report.orders().isEmpty());
    }
}
