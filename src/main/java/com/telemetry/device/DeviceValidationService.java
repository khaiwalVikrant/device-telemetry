package com.telemetry.device;

import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class DeviceValidationService {

    private final DeviceRegistryRepository repository;

    public DeviceValidationService(DeviceRegistryRepository repository) {
        this.repository = repository;
    }

    public Mono<DeviceProfile> requireActiveDevice(String deviceId) {
        return repository.findById(deviceId)
                .switchIfEmpty(Mono.error(new IllegalArgumentException("Unknown device: " + deviceId)))
                .flatMap(profile -> {
                    if (!profile.active()) {
                        return Mono.error(new IllegalStateException("Inactive device: " + deviceId));
                    }
                    return Mono.just(profile);
                });
    }

    public Mono<DeviceProfile> register(DeviceProfile profile) {
        return repository.save(profile).thenReturn(profile);
    }
}
