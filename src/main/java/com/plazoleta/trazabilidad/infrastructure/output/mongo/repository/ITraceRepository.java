package com.plazoleta.trazabilidad.infrastructure.output.mongo.repository;

import com.plazoleta.trazabilidad.infrastructure.output.mongo.document.TraceEventDocument;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface ITraceRepository extends MongoRepository<TraceEventDocument, String> {

    List<TraceEventDocument> findByOrderIdOrderByCreatedAtAsc(Long orderId);

    List<TraceEventDocument> findByClientIdOrderByCreatedAtAsc(Long clientId);

    List<TraceEventDocument> findByRestaurantIdOrderByCreatedAtAsc(Long restaurantId);
}
