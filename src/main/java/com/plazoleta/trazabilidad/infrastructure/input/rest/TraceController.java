package com.plazoleta.trazabilidad.infrastructure.input.rest;

import com.plazoleta.trazabilidad.application.dto.OrderTraceResponse;
import com.plazoleta.trazabilidad.application.dto.RestaurantDurationsResponse;
import com.plazoleta.trazabilidad.application.dto.TraceEventRequest;
import com.plazoleta.trazabilidad.application.handler.TraceHandler;
import com.plazoleta.trazabilidad.infrastructure.security.AuthUser;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/traces")
public class TraceController {

    private final TraceHandler traceHandler;

    public TraceController(TraceHandler traceHandler) {
        this.traceHandler = traceHandler;
    }

    /** Lo usa el microservicio plazoleta cada vez que un pedido cambia de estado. */
    @PostMapping
    public ResponseEntity<Void> record(@Valid @RequestBody TraceEventRequest request) {
        traceHandler.record(request);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    /** CLIENTE ve el historial de todos sus pedidos, con el tiempo en cada estado. */
    @GetMapping("/orders")
    public ResponseEntity<List<OrderTraceResponse>> myOrders(@AuthenticationPrincipal AuthUser user) {
        return ResponseEntity.ok(traceHandler.getClientTraces(user.id()));
    }

    /** CLIENTE ve el historial de uno de sus pedidos. */
    @GetMapping("/orders/{orderId}")
    public ResponseEntity<OrderTraceResponse> orderTrace(@PathVariable Long orderId,
                                                         @AuthenticationPrincipal AuthUser user) {
        return ResponseEntity.ok(traceHandler.getOrderTrace(orderId, user.id()));
    }

    /** PROPIETARIO ve cuánto tardó cada pedido entregado y cuáles superan el promedio. */
    @GetMapping("/restaurants/{restaurantId}/durations")
    public ResponseEntity<RestaurantDurationsResponse> durations(@PathVariable Long restaurantId,
                                                                 @AuthenticationPrincipal AuthUser user) {
        return ResponseEntity.ok(traceHandler.getRestaurantDurations(restaurantId, user.id()));
    }
}
