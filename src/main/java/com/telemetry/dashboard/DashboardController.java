package com.telemetry.dashboard;

import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

@RestController
@RequestMapping("/api/v1/dashboard")
public class DashboardController {

    private final DashboardQueryService dashboardQueryService;

    public DashboardController(DashboardQueryService dashboardQueryService) {
        this.dashboardQueryService = dashboardQueryService;
    }

    @GetMapping("/{deviceId}/summary")
    public Mono<TelemetrySummaryDto> getSummary(
            @PathVariable String deviceId,
            @RequestParam String day,
            @RequestParam(defaultValue = "2000") int limit
    ) {
        LocalDate date = LocalDate.parse(day);
        Instant from = date.atStartOfDay(ZoneOffset.UTC).toInstant();
        Instant to = date.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant().minusNanos(1);
        return dashboardQueryService.getDeviceSummary(deviceId, from, to, limit);
    }
}
