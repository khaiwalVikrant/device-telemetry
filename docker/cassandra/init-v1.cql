CREATE KEYSPACE IF NOT EXISTS telemetry
  WITH replication = {'class': 'SimpleStrategy', 'replication_factor': 1};

CREATE TABLE IF NOT EXISTS telemetry.devices (
    device_id text PRIMARY KEY,
    firmware_version text,
    zone text,
    sampling_rate_hz int,
    active boolean
);

CREATE TABLE IF NOT EXISTS telemetry.alert_rules (
    device_id text,
    metric_name text,
    min_threshold double,
    max_threshold double,
    severity text,
    PRIMARY KEY ((device_id), metric_name)
);

CREATE TABLE IF NOT EXISTS telemetry.alert_events (
    device_id text,
    triggered_at timestamp,
    metric_name text,
    observed_value double,
    severity text,
    PRIMARY KEY ((device_id), triggered_at, metric_name)
) WITH CLUSTERING ORDER BY (triggered_at DESC, metric_name ASC);

CREATE TABLE IF NOT EXISTS telemetry.sensor_readings_v1 (
    device_id text,
    recorded_at timestamp,
    metric_name text,
    metric_value double,
    payload text,
    PRIMARY KEY ((device_id), recorded_at, metric_name)
) WITH CLUSTERING ORDER BY (recorded_at DESC, metric_name ASC);
