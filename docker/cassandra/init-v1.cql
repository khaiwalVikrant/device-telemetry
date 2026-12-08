CREATE KEYSPACE IF NOT EXISTS telemetry
  WITH replication = {'class': 'SimpleStrategy', 'replication_factor': 1};

CREATE TABLE IF NOT EXISTS telemetry.sensor_readings_v1 (
    device_id text,
    recorded_at timestamp,
    metric_name text,
    metric_value double,
    payload text,
    PRIMARY KEY ((device_id), recorded_at, metric_name)
) WITH CLUSTERING ORDER BY (recorded_at DESC, metric_name ASC);
