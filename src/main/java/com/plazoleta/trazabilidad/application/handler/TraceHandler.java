package com.plazoleta.trazabilidad.application.handler;

import com.plazoleta.trazabilidad.application.dto.OrderDurationResponse;
import com.plazoleta.trazabilidad.application.dto.OrderTraceResponse;
import com.plazoleta.trazabilidad.application.dto.RestaurantDurationsResponse;
import com.plazoleta.trazabilidad.application.dto.TraceEventRequest;
import com.plazoleta.trazabilidad.application.dto.TraceStepResponse;
import com.plazoleta.trazabilidad.domain.api.ITraceServicePort;
import com.plazoleta.trazabilidad.domain.model.OrderTrace;
import com.plazoleta.trazabilidad.domain.model.RestaurantDurationReport;
import com.plazoleta.trazabilidad.domain.model.TraceEvent;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TraceHandler {

    private final ITraceServicePort traceServicePort;

    public TraceHandler(ITraceServicePort traceServicePort) {
        this.traceServicePort = traceServicePort;
    }

    public void record(TraceEventRequest r) {
        traceServicePort.record(new TraceEvent(null, r.orderId(), r.clientId(), r.restaurantId(),
                r.ownerId(), r.employeeId(), r.previousStatus(), r.newStatus(), null));
    }

    public OrderTraceResponse getOrderTrace(Long orderId, Long clientId) {
        return toResponse(traceServicePort.getOrderTrace(orderId, clientId));
    }

    public List<OrderTraceResponse> getClientTraces(Long clientId) {
        return traceServicePort.getClientTraces(clientId).stream().map(this::toResponse).toList();
    }

    public RestaurantDurationsResponse getRestaurantDurations(Long restaurantId, Long ownerId) {
        RestaurantDurationReport report = traceServicePort.getRestaurantDurations(restaurantId, ownerId);
        return new RestaurantDurationsResponse(
                report.restaurantId(),
                report.finishedOrders(),
                report.averageSeconds(),
                DurationFormatter.format(report.averageSeconds()),
                report.orders().stream()
                        .map(o -> new OrderDurationResponse(o.orderId(), o.totalSeconds(),
                                DurationFormatter.format(o.totalSeconds()), o.slowerThanAverage()))
                        .toList());
    }

    private OrderTraceResponse toResponse(OrderTrace t) {
        return new OrderTraceResponse(
                t.orderId(),
                t.restaurantId(),
                t.currentStatus(),
                t.steps().stream()
                        .map(s -> new TraceStepResponse(s.status(), s.enteredAt(), s.durationSeconds(),
                                DurationFormatter.format(s.durationSeconds())))
                        .toList(),
                t.totalSeconds(),
                DurationFormatter.format(t.totalSeconds()));
    }
}
