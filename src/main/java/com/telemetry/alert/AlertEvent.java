package com.telemetry.alert;

import java.time.Instant;

public record AlertEvent(
        String deviceId,
        Instant triggeredAt,
        String metricName,
        double observedValue,
        String severity
) {}
