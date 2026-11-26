package com.plazoleta.trazabilidad.domain.spi;

import com.plazoleta.trazabilidad.domain.model.TraceEvent;

import java.util.List;

public interface ITracePersistencePort {

    TraceEvent save(TraceEvent event);

    /** Ordenados del más antiguo al más reciente. */
    List<TraceEvent> findByOrderId(Long orderId);

    List<TraceEvent> findByClientId(Long clientId);

    List<TraceEvent> findByRestaurantId(Long restaurantId);
}
