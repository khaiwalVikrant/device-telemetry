package com.telemetry;

import com.telemetry.alert.AlertEvent;
import com.telemetry.alert.AlertRepository;
import com.telemetry.alert.AlertRule;
import com.telemetry.alert.ThresholdEvaluatorService;
import com.telemetry.model.SensorReading;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ThresholdEvaluatorServiceTest {

    @Test
    void recordsAlertWhenReadingExceedsMaxThreshold() {
        AlertRepository repo = mock(AlertRepository.class);
        AlertRule rule = new AlertRule("dev-001", "temp", 10.0, 80.0, "CRITICAL");
        SensorReading spike = new SensorReading("dev-001", Instant.parse("2026-12-08T11:00:00Z"), "temp", 95.4, "hot");

        when(repo.findRule("dev-001", "temp")).thenReturn(Mono.just(rule));
        when(repo.saveEvent(any(AlertEvent.class))).thenReturn(Mono.empty());

        ThresholdEvaluatorService service = new ThresholdEvaluatorService(repo);

        StepVerifier.create(service.evaluate(spike))
                .verifyComplete();

        verify(repo, times(1)).saveEvent(any(AlertEvent.class));
    }

    @Test
    void ignoresReadingWithinNormalRange() {
        AlertRepository repo = mock(AlertRepository.class);
        AlertRule rule = new AlertRule("dev-001", "temp", 10.0, 80.0, "CRITICAL");
        SensorReading normal = new SensorReading("dev-001", Instant.parse("2026-12-08T11:00:00Z"), "temp", 45.0, "ok");

        when(repo.findRule("dev-001", "temp")).thenReturn(Mono.just(rule));

        ThresholdEvaluatorService service = new TelemetryService(null, null, null) != null
                ? new ThresholdEvaluatorService(repo) : null;

        StepVerifier.create(service.evaluate(normal))
                .verifyComplete();

        verify(repo, never()).saveEvent(any());
    }
}
