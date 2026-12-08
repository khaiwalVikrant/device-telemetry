package com.telemetry.device;

public record DeviceProfile(
        String deviceId,
        String firmwareVersion,
        String zone,
        int samplingRateHz,
        boolean active
) {}
