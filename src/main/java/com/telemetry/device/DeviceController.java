package com.telemetry.device;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/devices")
public class DeviceController {

    private final DeviceValidationService validationService;

    public DeviceController(DeviceValidationService validationService) {
        this.validationService = validationService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<DeviceProfile> register(@RequestBody DeviceProfile profile) {
        return validationService.register(profile);
    }

    @GetMapping("/{deviceId}")
    public Mono<DeviceProfile> get(@PathVariable String deviceId) {
        return validationService.requireActiveDevice(deviceId);
    }
}
