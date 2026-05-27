#!/bin/bash
set -e

if [ -z "$DB_URL" ]; then
  echo "DB_URL is not set. Proceeding without waiting."
  exec "$@"
fi

# Extract host and port from JDBC URL like jdbc:mysql://host:3306/dbname
proto_removed=${DB_URL#jdbc:mysql://}
host_port=${proto_removed%%/*}
host=${host_port%%:*}
port=${host_port#*:}
if [ "$host" = "$port" ]; then
  # no port present
  port=3306
fi

echo "Waiting for database $host:$port..."
for i in $(seq 1 60); do
  if bash -c "</dev/tcp/$host/$port" >/dev/null 2>&1; then
    echo "Database $host:$port is available"
    exec "$@"
  fi
  sleep 1
done

echo "Timed out waiting for database $host:$port"
exit 1
