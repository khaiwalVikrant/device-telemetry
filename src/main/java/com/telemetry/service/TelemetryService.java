package com.telemetry.service;

import com.telemetry.model.SensorReading;
import com.telemetry.repository.SensorReadingV1Repository;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Instant;

@Service
public class TelemetryService {

    private final SensorReadingV1Repository v1Repository;

    public TelemetryService(SensorReadingV1Repository v1Repository) {
        this.v1Repository = v1Repository;
    }

    public Mono<Void> ingest(SensorReading reading) {
        return v1Repository.save(reading);
    }

    public Flux<SensorReading> queryReadings(String deviceId, Instant from, Instant to, int limit) {
        return v1Repository.findByDeviceAndRange(deviceId, from, to, limit);
    }
}
