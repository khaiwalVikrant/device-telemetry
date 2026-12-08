package com.telemetry.controller;

import com.telemetry.model.SensorReading;
import com.telemetry.service.TelemetryService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

@RestController
@RequestMapping("/api/v1/telemetry")
public class TelemetryController {

    private final TelemetryService telemetryService;

    public TelemetryController(TelemetryService telemetryService) {
        this.telemetryService = telemetryService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    public Mono<Void> ingest(@RequestBody SensorReading reading) {
        return telemetryService.ingest(reading);
    }

    @GetMapping("/{deviceId}")
    public Flux<SensorReading> getByDay(
            @PathVariable String deviceId,
            @RequestParam String day,
            @RequestParam(defaultValue = "500") int limit
    ) {
        LocalDate date = LocalDate.parse(day);
        Instant from = date.atStartOfDay(ZoneOffset.UTC).toInstant();
        Instant to = date.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant().minusNanos(1);
        return telemetryService.queryReadings(deviceId, from, to, limit);
    }
}
