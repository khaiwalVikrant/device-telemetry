package com.telemetry.repository;

import com.datastax.oss.driver.api.core.CqlSession;
import com.datastax.oss.driver.api.core.cql.PreparedStatement;
import com.datastax.oss.driver.api.core.cql.Row;
import com.telemetry.model.SensorReading;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.Objects;

@Repository
public class SensorReadingV2Repository {

    private static final DateTimeFormatter DAY_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd").withZone(ZoneOffset.UTC);
    private final CqlSession session;
    private final PreparedStatement insertStmt, selectByShardStmt;

    public SensorReadingV2Repository(CqlSession session) {
        this.session = session;
        this.insertStmt = session.prepare(
                "insert into sensor_readings_v2 (device_id, day_bucket, shard_id, " +
                        "recorded_at, metric_name, metric_value, payload) " +
                        "values (?,?,?,?,?,?,?)");
        this.selectByShardStmt = session.prepare(
                "select device_id, recorded_at, metric_name, metric_value from " +
                        "sensor_readings_v2 where device_id = ? and day_bucket = ? and " +
                        "shard_id = ? and recorded_at >= ? and recorded_at <= ? limit ?");
    }

    public int shardFor(String deviceId, Instant recordedAt,
                        int shardCount) {
        return Math.floorMod(Objects.hash(deviceId, recordedAt), shardCount);
    }

    public String dayBucketFor(Instant recordedAt) {
        return DAY_FMT.format(recordedAt);

    }



    public Mono<Void> save(SensorReading r, int shardCount) {
        int shardId = shardFor(r.deviceId(), r.recordedAt(), shardCount);
        return Mono.fromCompletionStage(
                session.executeAsync(
                        insertStmt.bind(r.deviceId(), dayBucketFor(r.recordedAt()), shardId,
                                r.recordedAt(), r.metricName(), r.metricValue(), r.payload())
                )
        ).then();
    }

    public Flux<SensorReading> findByDeviceAndDay(String deviceId,
                                                  Instant from, Instant to, int limit,
                                                  int shardCount, int fanoutConcurrency) {
        String dayBucket = dayBucketFor(from);
        int perShardLimit = Math.max(10, (int) Math.ceil((double) limit / shardCount) + 10);
        return Flux.range(0, shardCount)
                .flatMap(shardId -> Flux.from(
                        session.executeReactive(selectByShardStmt.bind(deviceId, dayBucket,
                                shardId, from, to, perShardLimit))
                ).map(this::mapRow), fanoutConcurrency)
                .sort(Comparator.comparing(SensorReading::recordedAt).reversed()).take(limit);
    }

    private SensorReading mapRow(Row row) {
        return new SensorReading(
                row.getString("device_id"), row.getInstant("recorded_at"),
                row.getString("metric_name"), row.getDouble("metric_value"), "");
    }
}
