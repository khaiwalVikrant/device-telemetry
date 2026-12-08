package com.telemetry.model;

import java.time.Instant;

public record SensorReading(
        String deviceId,
        Instant recordedAt,
        String metricName,
        double metricValue,
        String payload
) {}
