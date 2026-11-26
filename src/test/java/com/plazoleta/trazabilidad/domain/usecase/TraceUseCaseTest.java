package com.plazoleta.trazabilidad.domain.usecase;

import com.plazoleta.trazabilidad.domain.exception.DomainException;
import com.plazoleta.trazabilidad.domain.exception.ForbiddenOperationException;
import com.plazoleta.trazabilidad.domain.exception.ResourceNotFoundException;
import com.plazoleta.trazabilidad.domain.model.OrderTrace;
import com.plazoleta.trazabilidad.domain.model.RestaurantDurationReport;
import com.plazoleta.trazabilidad.domain.model.TraceEvent;
import com.plazoleta.trazabilidad.domain.spi.ITracePersistencePort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TraceUseCaseTest {

    private static final LocalDateTime BASE = LocalDateTime.of(2026, 11, 20, 12, 0, 0);

    @Mock
    private ITracePersistencePort persistencePort;

    @InjectMocks
    private TraceUseCase useCase;

    private TraceEvent event(String status, long minutes) {
        return new TraceEvent("x", 1L, 5L, 1L, 10L, null, null, status, BASE.plusMinutes(minutes));
    }

    @Test
    void record_stampsCreationTime() {
        TraceEvent incoming = new TraceEvent(null, 1L, 5L, 1L, 10L, null, null, "PENDIENTE", null);

        useCase.record(incoming);

        ArgumentCaptor<TraceEvent> captor = ArgumentCaptor.forClass(TraceEvent.class);
        verify(persistencePort).save(captor.capture());
        assertNotNull(captor.getValue().createdAt());
    }

    @Test
    void record_blankStatus_throwsDomainException() {
        TraceEvent incoming = new TraceEvent(null, 1L, 5L, 1L, 10L, null, null, " ", null);

        assertThrows(DomainException.class, () -> useCase.record(incoming));
        verify(persistencePort, never()).save(any());
    }

    @Test
    void getOrderTrace_ok_forTheOwnerClient() {
        when(persistencePort.findByOrderId(1L)).thenReturn(
                List.of(event("PENDIENTE", 0), event("EN_PREPARACION", 2)));

        OrderTrace trace = useCase.getOrderTrace(1L, 5L);

        assertEquals("EN_PREPARACION", trace.currentStatus());
    }

    @Test
    void getOrderTrace_orderOfAnotherClient_throwsForbidden() {
        when(persistencePort.findByOrderId(1L)).thenReturn(List.of(event("PENDIENTE", 0)));

        assertThrows(ForbiddenOperationException.class, () -> useCase.getOrderTrace(1L, 99L));
    }

    @Test
    void getOrderTrace_withoutEvents_throwsNotFound() {
        when(persistencePort.findByOrderId(1L)).thenReturn(List.of());

        assertThrows(ResourceNotFoundException.class, () -> useCase.getOrderTrace(1L, 5L));
    }

    @Test
    void getRestaurantDurations_notTheOwner_throwsForbidden() {
        when(persistencePort.findByRestaurantId(1L)).thenReturn(List.of(event("PENDIENTE", 0)));

        assertThrows(ForbiddenOperationException.class, () -> useCase.getRestaurantDurations(1L, 99L));
    }

    @Test
    void getRestaurantDurations_noEvents_returnsEmptyReport() {
        when(persistencePort.findByRestaurantId(1L)).thenReturn(List.of());

        RestaurantDurationReport report = useCase.getRestaurantDurations(1L, 10L);

        assertEquals(0, report.finishedOrders());
    }
}
