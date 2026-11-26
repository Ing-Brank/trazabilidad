package com.plazoleta.trazabilidad.infrastructure.config;

import com.plazoleta.trazabilidad.domain.api.ITraceServicePort;
import com.plazoleta.trazabilidad.domain.spi.ITracePersistencePort;
import com.plazoleta.trazabilidad.domain.usecase.TraceUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BeanConfig {

    @Bean
    public ITraceServicePort traceServicePort(ITracePersistencePort persistencePort) {
        return new TraceUseCase(persistencePort);
    }
}
