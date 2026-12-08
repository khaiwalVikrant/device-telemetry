package com.telemetry;

import com.telemetry.model.SensorReading;
import com.telemetry.repository.SensorReadingV1Repository;
import com.telemetry.service.TelemetryService;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.Instant;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class TelemetryServiceBaselineTest {

    @Test
    void ingestDelegatesToV1Repository() {
        SensorReadingV1Repository v1Repo = mock(SensorReadingV1Repository.class);
        SensorReading reading = new SensorReading("dev-001", Instant.parse("2026-12-08T10:00:00Z"), "temp", 42.5, "ok");
        when(v1Repo.save(reading)).thenReturn(Mono.empty());

        TelemetryService service = new TelemetryService(v1Repo);

        StepVerifier.create(service.ingest(reading))
                .verifyComplete();

        verify(v1Repo, times(1)).save(reading);
    }

    @Test
    void queryReadingsReturnsOrderedV1Stream() {
        SensorReadingV1Repository v1Repo = mock(SensorReadingV1Repository.class);
        Instant from = Instant.parse("2026-12-08T00:00:00Z");
        Instant to = Instant.parse("2026-12-08T23:59:59Z");
        SensorReading r1 = new SensorReading("dev-001", Instant.parse("2026-12-08T10:01:00Z"), "temp", 43.0, "ok");
        SensorReading r2 = new SensorReading("dev-001", Instant.parse("2026-12-08T10:00:00Z"), "temp", 42.5, "ok");

        when(v1Repo.findByDeviceAndRange("dev-001", from, to, 100)).thenReturn(Flux.just(r1, r2));

        TelemetryService service = new TelemetryService(v1Repo);

        StepVerifier.create(service.queryReadings("dev-001", from, to, 100))
                .expectNext(r1, r2)
                .verifyComplete();
    }
}
