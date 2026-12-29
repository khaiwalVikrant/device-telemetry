create table if not exists telemetry.sensor_readings_v2 (
    device_id text, day_bucket text, shard_id int,
    recorded_at timestamp, metric_name text, metric_value double, payload text,
    primary key ((device_id, day_bucket, shard_id), recorded_at, metric_name)
) with clustering order by (recorded_at desc, metric_name asc)
and compaction  = {
    'class': 'TimeWindowCompactionStrategy',
    'compaction_window_unit': 'DAYS',
    'compaction_window_size': 1
} and gc_grace_seconds = 86400;