package com.plazoleta.trazabilidad.infrastructure.output.mongo.adapter;

import com.plazoleta.trazabilidad.domain.model.TraceEvent;
import com.plazoleta.trazabilidad.domain.spi.ITracePersistencePort;
import com.plazoleta.trazabilidad.infrastructure.output.mongo.document.TraceEventDocument;
import com.plazoleta.trazabilidad.infrastructure.output.mongo.repository.ITraceRepository;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class TraceMongoAdapter implements ITracePersistencePort {

    private final ITraceRepository repository;

    public TraceMongoAdapter(ITraceRepository repository) {
        this.repository = repository;
    }

    @Override
    public TraceEvent save(TraceEvent event) {
        return toDomain(repository.save(toDocument(event)));
    }

    @Override
    public List<TraceEvent> findByOrderId(Long orderId) {
        return repository.findByOrderIdOrderByCreatedAtAsc(orderId).stream().map(this::toDomain).toList();
    }

    @Override
    public List<TraceEvent> findByClientId(Long clientId) {
        return repository.findByClientIdOrderByCreatedAtAsc(clientId).stream().map(this::toDomain).toList();
    }

    @Override
    public List<TraceEvent> findByRestaurantId(Long restaurantId) {
        return repository.findByRestaurantIdOrderByCreatedAtAsc(restaurantId).stream().map(this::toDomain).toList();
    }

    private TraceEventDocument toDocument(TraceEvent e) {
        TraceEventDocument d = new TraceEventDocument();
        d.setId(e.id());
        d.setOrderId(e.orderId());
        d.setClientId(e.clientId());
        d.setRestaurantId(e.restaurantId());
        d.setOwnerId(e.ownerId());
        d.setEmployeeId(e.employeeId());
        d.setPreviousStatus(e.previousStatus());
        d.setNewStatus(e.newStatus());
        d.setCreatedAt(e.createdAt());
        return d;
    }

    private TraceEvent toDomain(TraceEventDocument d) {
        return new TraceEvent(d.getId(), d.getOrderId(), d.getClientId(), d.getRestaurantId(),
                d.getOwnerId(), d.getEmployeeId(), d.getPreviousStatus(), d.getNewStatus(), d.getCreatedAt());
    }
}
