package com.plazoleta.trazabilidad.domain.api;

import com.plazoleta.trazabilidad.domain.model.OrderTrace;
import com.plazoleta.trazabilidad.domain.model.RestaurantDurationReport;
import com.plazoleta.trazabilidad.domain.model.TraceEvent;

import java.util.List;

public interface ITraceServicePort {

    void record(TraceEvent event);

    OrderTrace getOrderTrace(Long orderId, Long clientId);

    List<OrderTrace> getClientTraces(Long clientId);

    RestaurantDurationReport getRestaurantDurations(Long restaurantId, Long ownerId);
}
