package com.telemetry.dashboard;

import com.telemetry.device.DeviceProfile;
import com.telemetry.device.DeviceValidationService;
import com.telemetry.model.SensorReading;
import com.telemetry.service.TelemetryService;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.DoubleSummaryStatistics;
import java.util.List;

@Service
public class DashboardQueryService {

    private final TelemetryService telemetryService;
    private final DeviceValidationService deviceValidationService;

    public DashboardQueryService(
            TelemetryService telemetryService,
            DeviceValidationService deviceValidationService
    ) {
        this.telemetryService = telemetryService;
        this.deviceValidationService = deviceValidationService;
    }

    public Mono<TelemetrySummaryDto> getDeviceSummary(String deviceId, Instant from, Instant to, int limit) {
        Mono<DeviceProfile> deviceMono = deviceValidationService.requireActiveDevice(deviceId);
        Mono<List<SensorReading>> readingsMono = telemetryService.queryReadings(deviceId, from, to, limit).collectList();

        return Mono.zip(deviceMono, readingsMono)
                .map(tuple -> buildSummary(tuple.getT1(), tuple.getT2()));
    }

    private TelemetrySummaryDto buildSummary(DeviceProfile profile, List<SensorReading> readings) {
        if (readings.isEmpty()) {
            return new TelemetrySummaryDto(
                    profile.deviceId(),
                    profile.zone(),
                    profile.samplingRateHz(),
                    0L,
                    0.0,
                    0.0,
                    0.0,
                    null
            );
        }

        DoubleSummaryStatistics stats = readings.stream()
                .mapToDouble(SensorReading::metricValue)
                .summaryStatistics();

        Instant latest = readings.get(0).recordedAt();

        return new TelemetrySummaryDto(
                profile.deviceId(),
                profile.zone(),
                profile.samplingRateHz(),
                stats.getCount(),
                stats.getMin(),
                stats.getMax(),
                stats.getAverage(),
                latest
        );
    }
}
