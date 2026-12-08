package com.telemetry.alert;

import com.datastax.oss.driver.api.core.CqlSession;
import com.datastax.oss.driver.api.core.cql.PreparedStatement;
import com.datastax.oss.driver.api.core.cql.Row;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public class AlertRepository {

    private final CqlSession session;
    private final PreparedStatement selectRuleStmt;
    private final PreparedStatement insertEventStmt;
    private final PreparedStatement selectRecentEventsStmt;

    public AlertRepository(CqlSession session) {
        this.session = session;
        this.selectRuleStmt = session.prepare(
                "SELECT device_id, metric_name, min_threshold, max_threshold, severity FROM telemetry.alert_rules WHERE device_id = ? AND metric_name = ?"
        );
        this.insertEventStmt = session.prepare(
                "INSERT INTO telemetry.alert_events (device_id, triggered_at, metric_name, observed_value, severity) VALUES (?, ?, ?, ?, ?)"
        );
        this.selectRecentEventsStmt = session.prepare(
                "SELECT device_id, triggered_at, metric_name, observed_value, severity FROM telemetry.alert_events WHERE device_id = ? LIMIT ?"
        );
    }

    public Mono<AlertRule> findRule(String deviceId, String metricName) {
        return Mono.from(session.executeReactive(selectRuleStmt.bind(deviceId, metricName)))
                .map(this::mapRule);
    }

    public Mono<Void> saveEvent(AlertEvent event) {
        return Mono.fromCompletionStage(
                session.executeAsync(insertEventStmt.bind(
                        event.deviceId(),
                        event.triggeredAt(),
                        event.metricName(),
                        event.observedValue(),
                        event.severity()
                ))
        ).then();
    }

    public Flux<AlertEvent> findRecentEvents(String deviceId, int limit) {
        return Flux.from(session.executeReactive(selectRecentEventsStmt.bind(deviceId, limit)))
                .map(this::mapEvent);
    }

    private AlertRule mapRule(Row row) {
        return new AlertRule(
                row.getString("device_id"),
                row.getString("metric_name"),
                row.getDouble("min_threshold"),
                row.getDouble("max_threshold"),
                row.getString("severity")
        );
    }

    private AlertEvent mapEvent(Row row) {
        return new AlertEvent(
                row.getString("device_id"),
                row.getInstant("triggered_at"),
                row.getString("metric_name"),
                row.getDouble("observed_value"),
                row.getString("severity")
        );
    }
}
