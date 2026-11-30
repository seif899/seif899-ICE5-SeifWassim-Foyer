#!/usr/bin/env bash
# Provisions the Prometheus datasource and the Foyer dashboard in an existing Grafana.
# Usage: GRAFANA_PASSWORD=... ./monitoring/setup-grafana.sh
set -euo pipefail

GRAFANA_URL="${GRAFANA_URL:-http://localhost:3000}"
AUTH="${GRAFANA_USER:-admin}:${GRAFANA_PASSWORD:?set GRAFANA_PASSWORD}"
PROM_URL="${PROM_URL:-http://172.17.0.1:9090}"
DIR="$(cd "$(dirname "$0")" && pwd)"

echo "== datasource =="
curl -s -o /dev/null -w "HTTP %{http_code}\n" -u "$AUTH" -H 'Content-Type: application/json' \
  -X POST "$GRAFANA_URL/api/datasources" \
  -d "{\"name\":\"Prometheus\",\"uid\":\"foyer-prometheus\",\"type\":\"prometheus\",\"access\":\"proxy\",\"url\":\"$PROM_URL\",\"isDefault\":true}"

echo "== dashboard =="
python3 - "$DIR/grafana-dashboard.json" <<'PY' | curl -s -u "$AUTH" -H 'Content-Type: application/json' -X POST "$GRAFANA_URL/api/dashboards/db" -d @-
import json, sys
dash = json.load(open(sys.argv[1]))
dash.pop("id", None)
print(json.dumps({"dashboard": dash, "overwrite": True}))
PY
echo
