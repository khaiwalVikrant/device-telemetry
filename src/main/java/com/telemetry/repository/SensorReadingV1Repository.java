package com.telemetry.repository;

import com.datastax.oss.driver.api.core.CqlSession;
import com.datastax.oss.driver.api.core.cql.PreparedStatement;
import com.datastax.oss.driver.api.core.cql.Row;
import com.telemetry.model.SensorReading;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Instant;

@Repository
public class SensorReadingV1Repository {

    private final CqlSession session;
    private final PreparedStatement insertStmt;
    private final PreparedStatement selectByDeviceAndRangeStmt;

    public SensorReadingV1Repository(CqlSession session) {
        this.session = session;
        this.insertStmt = session.prepare(
                "INSERT INTO telemetry.sensor_readings_v1 (device_id, recorded_at, metric_name, metric_value, payload) VALUES (?, ?, ?, ?, ?)"
        );
        this.selectByDeviceAndRangeStmt = session.prepare(
                "SELECT device_id, recorded_at, metric_name, metric_value, payload FROM telemetry.sensor_readings_v1 WHERE device_id = ? AND recorded_at >= ? AND recorded_at <= ? LIMIT ?"
        );
    }

    public Mono<Void> save(SensorReading r) {
        return Mono.fromCompletionStage(
                session.executeAsync(insertStmt.bind(
                        r.deviceId(), r.recordedAt(), r.metricName(), r.metricValue(), r.payload()
                ))
        ).then();
    }

    public Flux<SensorReading> findByDeviceAndRange(String deviceId, Instant from, Instant to, int limit) {
        return Flux.from(
                session.executeReactive(selectByDeviceAndRangeStmt.bind(deviceId, from, to, limit))
        ).map(this::mapRow);
    }

    private SensorReading mapRow(Row row) {
        return new SensorReading(
                row.getString("device_id"),
                row.getInstant("recorded_at"),
                row.getString("metric_name"),
                row.getDouble("metric_value"),
                row.getString("payload")
        );
    }
}
