package com.telemetry.dashboard;

import java.time.Instant;

public record TelemetrySummaryDto(
        String deviceId,
        String zone,
        int samplingRateHz,
        long sampleCount,
        double minValue,
        double maxValue,
        double avgValue,
        Instant latestReadingAt
) {}
