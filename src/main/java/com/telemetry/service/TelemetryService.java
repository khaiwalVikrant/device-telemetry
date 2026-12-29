package com.telemetry.service;

import com.telemetry.alert.ThresholdEvaluatorService;
import com.telemetry.device.DeviceValidationService;
import com.telemetry.model.SensorReading;
import com.telemetry.repository.SensorReadingV1Repository;
import com.telemetry.repository.SensorReadingV2Repository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Instant;

@Service
public class TelemetryService {
private final SensorReadingV2Repository v2Repository;
private static final Logger log = LoggerFactory.getLogger(TelemetryService.class);
    private final SensorReadingV1Repository v1Repository;
    private final DeviceValidationService deviceValidationService;
    private final ThresholdEvaluatorService thresholdEvaluatorService;
    @Value("${telemetry.storage.read-mode:v1}")
    private String readMode = "v1";
    @Value("${telemetry.storage.dual-write-enabled:false}")
    private boolean dualWriteEnabled = false;
    @Value("${telemetry.storage.shard-count:4}")
    private int shardCount = 4;
    @Value("${telemetry.storage.fanout-concurrency:2}")
    private int fanoutConcurrency = 2;

    public TelemetryService(
            SensorReadingV1Repository v1Repository,
            DeviceValidationService deviceValidationService,
            ThresholdEvaluatorService thresholdEvaluatorService
    ) {
        this(v1Repository, deviceValidationService, thresholdEvaluatorService, null);
    }

    @Autowired
    public TelemetryService(
            SensorReadingV1Repository v1Repository,
            DeviceValidationService deviceValidationService,
            ThresholdEvaluatorService thresholdEvaluatorService, SensorReadingV2Repository v2Repository
    ) {
        this.v1Repository = v1Repository;
        this.deviceValidationService = deviceValidationService;
        this.thresholdEvaluatorService = thresholdEvaluatorService;
        this.v2Repository = v2Repository;
    }

    public Mono<Void> ingest(SensorReading reading) {
        Mono<Void> v2Write = (dualWriteEnabled && v2Repository != null) ?
        v2Repository.save(reading, shardCount)
                .onErrorResume(ex -> {
                    log.warn("failed for {}", reading.deviceId(), ex);
                    return Mono.empty();
                })
        : Mono.empty();
        return deviceValidationService.requireActiveDevice(reading.deviceId())
                .then(v1Repository.save(reading))
                .then(v2Write)
                .then(thresholdEvaluatorService.evaluate(reading));
    }

    public Flux<SensorReading> queryReadings(String deviceId, Instant from, Instant to, int limit) {
        if("v2".equalsIgnoreCase(readMode) && v2Repository != null) {
            return v2Repository.findByDeviceAndDay(deviceId,from,to,limit,shardCount,fanoutConcurrency);
        }
        return v1Repository.findByDeviceAndRange(deviceId, from, to, limit);
    }
}
