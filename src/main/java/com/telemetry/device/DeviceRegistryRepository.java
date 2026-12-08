package com.telemetry.device;

import com.datastax.oss.driver.api.core.CqlSession;
import com.datastax.oss.driver.api.core.cql.PreparedStatement;
import com.datastax.oss.driver.api.core.cql.Row;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

@Repository
public class DeviceRegistryRepository {

    private final CqlSession session;
    private final PreparedStatement selectStmt;
    private final PreparedStatement upsertStmt;

    public DeviceRegistryRepository(CqlSession session) {
        this.session = session;
        this.selectStmt = session.prepare(
                "SELECT device_id, firmware_version, zone, sampling_rate_hz, active FROM telemetry.devices WHERE device_id = ?"
        );
        this.upsertStmt = session.prepare(
                "INSERT INTO telemetry.devices (device_id, firmware_version, zone, sampling_rate_hz, active) VALUES (?, ?, ?, ?, ?)"
        );
    }

    public Mono<DeviceProfile> findById(String deviceId) {
        return Mono.from(session.executeReactive(selectStmt.bind(deviceId)))
                .map(this::mapRow);
    }

    public Mono<Void> save(DeviceProfile profile) {
        return Mono.fromCompletionStage(
                session.executeAsync(upsertStmt.bind(
                        profile.deviceId(),
                        profile.firmwareVersion(),
                        profile.zone(),
                        profile.samplingRateHz(),
                        profile.active()
                ))
        ).then();
    }

    private DeviceProfile mapRow(Row row) {
        return new DeviceProfile(
                row.getString("device_id"),
                row.getString("firmware_version"),
                row.getString("zone"),
                row.getInt("sampling_rate_hz"),
                row.getBoolean("active")
        );
    }
}
