package com.telemetry.service;

import com.telemetry.alert.ThresholdEvaluatorService;
import com.telemetry.device.DeviceValidationService;
import com.telemetry.model.SensorReading;
import com.telemetry.repository.SensorReadingV1Repository;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Instant;

@Service
public class TelemetryService {

    private final SensorReadingV1Repository v1Repository;
    private final DeviceValidationService deviceValidationService;
    private final ThresholdEvaluatorService thresholdEvaluatorService;

    public TelemetryService(
            SensorReadingV1Repository v1Repository,
            DeviceValidationService deviceValidationService,
            ThresholdEvaluatorService thresholdEvaluatorService
    ) {
        this.v1Repository = v1Repository;
        this.deviceValidationService = deviceValidationService;
        this.thresholdEvaluatorService = thresholdEvaluatorService;
    }

    public Mono<Void> ingest(SensorReading reading) {
        return deviceValidationService.requireActiveDevice(reading.deviceId())
                .then(v1Repository.save(reading))
                .then(thresholdEvaluatorService.evaluate(reading));
    }

    public Flux<SensorReading> queryReadings(String deviceId, Instant from, Instant to, int limit) {
        return v1Repository.findByDeviceAndRange(deviceId, from, to, limit);
    }
}
