package com.plazoleta.trazabilidad.domain.usecase;

import com.plazoleta.trazabilidad.domain.api.ITraceServicePort;
import com.plazoleta.trazabilidad.domain.exception.DomainException;
import com.plazoleta.trazabilidad.domain.exception.ForbiddenOperationException;
import com.plazoleta.trazabilidad.domain.exception.ResourceNotFoundException;
import com.plazoleta.trazabilidad.domain.model.OrderTrace;
import com.plazoleta.trazabilidad.domain.model.RestaurantDurationReport;
import com.plazoleta.trazabilidad.domain.model.TraceEvent;
import com.plazoleta.trazabilidad.domain.spi.ITracePersistencePort;

import java.time.LocalDateTime;
import java.util.List;

public class TraceUseCase implements ITraceServicePort {

    private final ITracePersistencePort persistencePort;

    public TraceUseCase(ITracePersistencePort persistencePort) {
        this.persistencePort = persistencePort;
    }

    @Override
    public void record(TraceEvent event) {
        if (event.newStatus() == null || event.newStatus().isBlank()) {
            throw new DomainException("El nuevo estado es obligatorio");
        }
        persistencePort.save(event.withCreatedAt(LocalDateTime.now()));
    }

    @Override
    public OrderTrace getOrderTrace(Long orderId, Long clientId) {
        List<TraceEvent> events = persistencePort.findByOrderId(orderId);
        if (events.isEmpty()) {
            throw new ResourceNotFoundException("No hay trazabilidad registrada para el pedido " + orderId);
        }
        if (!clientId.equals(events.get(0).clientId())) {
            throw new ForbiddenOperationException("Este pedido no te pertenece");
        }
        return TraceCalculator.buildOrderTrace(events);
    }

    @Override
    public List<OrderTrace> getClientTraces(Long clientId) {
        return TraceCalculator.buildOrderTraces(persistencePort.findByClientId(clientId));
    }

    @Override
    public RestaurantDurationReport getRestaurantDurations(Long restaurantId, Long ownerId) {
        List<TraceEvent> events = persistencePort.findByRestaurantId(restaurantId);
        if (events.isEmpty()) {
            return new RestaurantDurationReport(restaurantId, 0, null, List.of());
        }
        if (!ownerId.equals(events.get(0).ownerId())) {
            throw new ForbiddenOperationException("Solo el propietario del restaurante puede ver sus tiempos");
        }
        return TraceCalculator.buildReport(restaurantId, events);
    }
}
