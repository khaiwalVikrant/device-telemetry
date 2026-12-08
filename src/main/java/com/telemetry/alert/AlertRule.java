package com.telemetry.alert;

public record AlertRule(
        String deviceId,
        String metricName,
        double minThreshold,
        double maxThreshold,
        String severity
) {}
