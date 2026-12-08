package com.telemetry.health;

import com.datastax.oss.driver.api.core.CqlSession;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

@Component
public class CassandraHealthIndicator implements HealthIndicator {

    private final CqlSession session;

    public CassandraHealthIndicator(CqlSession session) {
        this.session = session;
    }

    @Override
    public Health health() {
        try {
            session.execute("SELECT release_version FROM system.local");
            return Health.up().withDetail("keyspace", "telemetry").build();
        } catch (Exception ex) {
            return Health.down(ex).build();
        }
    }
}
