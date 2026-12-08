package com.telemetry;

import com.telemetry.dashboard.DashboardQueryService;
import com.telemetry.device.DeviceProfile;
import com.telemetry.device.DeviceValidationService;
import com.telemetry.model.SensorReading;
import com.telemetry.service.TelemetryService;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class DashboardQueryServiceTest {

    @Test
    void aggregatesRollingStatsForActiveDevice() {
        TelemetryService telemetryService = mock(TelemetryService.class);
        DeviceValidationService deviceService = mock(DeviceValidationService.class);

        DeviceProfile profile = new DeviceProfile("dev-001", "2.1.0", "plant-north", 200, true);
        Instant from = Instant.parse("2026-12-08T00:00:00Z");
        Instant to = Instant.parse("2026-12-08T23:59:59Z");

        SensorReading latest = new SensorReading("dev-001", Instant.parse("2026-12-08T12:05:00Z"), "vibration", 30.0, "p");
        SensorReading older = new SensorReading("dev-001", Instant.parse("2026-12-08T12:00:00Z"), "vibration", 10.0, "p");

        when(deviceService.requireActiveDevice("dev-001")).thenReturn(Mono.just(profile));
        when(telemetryService.queryReadings("dev-001", from, to, 100)).thenReturn(Flux.just(latest, older));

        DashboardQueryService dashboard = new DashboardQueryService(telemetryService, deviceService);

        StepVerifier.create(dashboard.getDeviceSummary("dev-001", from, to, 100))
                .assertNext(dto -> {
                    assertEquals("dev-001", dto.deviceId());
                    assertEquals("plant-north", dto.zone());
                    assertEquals(2L, dto.sampleCount());
                    assertEquals(10.0, dto.minValue());
                    assertEquals(30.0, dto.maxValue());
                    assertEquals(20.0, dto.avgValue());
                    assertEquals(latest.recordedAt(), dto.latestReadingAt());
                })
                .verifyComplete();
    }
}
