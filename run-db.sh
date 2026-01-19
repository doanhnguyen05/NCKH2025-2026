#!/usr/bin/env bash
set -e

echo "==> Start Elasticsearch (if not running)..."
docker compose up -d

echo "==> Waiting Elasticsearch ready..."
until curl -s http://localhost:9200 >/dev/null; do
  sleep 1
done
echo "==> Elasticsearch is ready at http://localhost:9200"

#echo "==> Init MySQL database/tables on existing local-mysql (3306)..."
## Chạy init.sql bên trong container local-mysql (bạn đang có)
#docker exec -i local-mysql mysql -uroot -pDoanh2k5 < db/init.sql

echo "==> DONE."
#echo "MySQL: localhost:3306 (container local-mysql)"
echo "ES:    http://localhost:9200"
