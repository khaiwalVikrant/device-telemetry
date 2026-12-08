package com.telemetry.alert;

import com.telemetry.model.SensorReading;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class ThresholdEvaluatorService {

    private final AlertRepository alertRepository;

    public ThresholdEvaluatorService(AlertRepository alertRepository) {
        this.alertRepository = alertRepository;
    }

    public Mono<Void> evaluate(SensorReading reading) {
        return alertRepository.findRule(reading.deviceId(), reading.metricName())
                .filter(rule -> reading.metricValue() < rule.minThreshold() || reading.metricValue() > rule.maxThreshold())
                .flatMap(rule -> alertRepository.saveEvent(new AlertEvent(
                        reading.deviceId(),
                        reading.recordedAt(),
                        reading.metricName(),
                        reading.metricValue(),
                        rule.severity()
                )));
    }
}
