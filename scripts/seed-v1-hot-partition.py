import datetime
import sys
from cassandra.cluster import Cluster
from cassandra.concurrent import execute_concurrent_with_args

device_id = sys.argv[1] if len(sys.argv) > 1 else "dev-hot-001"
total_rows = int(sys.argv[2]) if len(sys.argv) > 2 else 60000
payload_size = int(sys.argv[3]) if len(sys.argv) > 3 else 2048

cluster = Cluster(["127.0.0.1"], port=9042)
session = cluster.connect("telemetry")

session.execute(
    "INSERT INTO devices (device_id, firmware_version, zone, sampling_rate_hz, active) VALUES (%s, %s, %s, %s, %s)",
    (device_id, "3.4.1", "turbine-hall-1", 1000, True),
)

insert_stmt = session.prepare(
    "INSERT INTO sensor_readings_v1 (device_id, recorded_at, metric_name, metric_value, payload) VALUES (?, ?, ?, ?, ?)"
)

base_ts = datetime.datetime(2026, 12, 8, 0, 0, 0, tzinfo=datetime.timezone.utc)
payload = "x" * payload_size

params = [
    (device_id, base_ts + datetime.timedelta(milliseconds=i), "vibration_rms", 15.0 + (i % 50) * 0.1, payload)
    for i in range(total_rows)
]

execute_concurrent_with_args(session, insert_stmt, params, concurrency=64)
print(f"Seeded {total_rows} rows (~{(total_rows * payload_size) // (1024 * 1024)} MB) into sensor_readings_v1 for {device_id}")
cluster.shutdown()
