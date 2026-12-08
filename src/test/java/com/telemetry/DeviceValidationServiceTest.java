package com.telemetry;

import com.telemetry.device.DeviceProfile;
import com.telemetry.device.DeviceRegistryRepository;
import com.telemetry.device.DeviceValidationService;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.Mockito.*;

class DeviceValidationServiceTest {

    @Test
    void rejectsUnknownDevice() {
        DeviceRegistryRepository repo = mock(DeviceRegistryRepository.class);
        when(repo.findById("missing")).thenReturn(Mono.empty());

        DeviceValidationService service = new DeviceValidationService(repo);

        StepVerifier.create(service.requireActiveDevice("missing"))
                .expectError(IllegalArgumentException.class)
                .verify();
    }

    @Test
    void rejectsInactiveDevice() {
        DeviceRegistryRepository repo = mock(DeviceRegistryRepository.class);
        when(repo.findById("dev-off")).thenReturn(Mono.just(new DeviceProfile("dev-off", "1.0", "zone-b", 50, false)));

        DeviceValidationService service = new DeviceValidationService(repo);

        StepVerifier.create(service.requireActiveDevice("dev-off"))
                .expectError(IllegalStateException.class)
                .verify();
    }
}
