#!/usr/bin/env bash
set -euo pipefail

APP_DIR="/home/administrator/sozlab-api"
DB_NAME="sozlab"
DB_USER="sozlab"
DB_PASS="${SOZLAB_DB_PASS:-}"

if [ -z "$DB_PASS" ]; then
  if [ -f "$APP_DIR/.env" ]; then
    DB_PASS=$(grep -E '^DATABASE_URL=' "$APP_DIR/.env" | sed -E 's|.*://[^:]+:([^@]+)@.*|\1|' || true)
  fi
fi

if [ -z "$DB_PASS" ]; then
  DB_PASS=$(openssl rand -hex 16)
  cat > "$APP_DIR/.env" <<EOF
DATABASE_URL=postgresql://${DB_USER}:${DB_PASS}@127.0.0.1:5432/${DB_NAME}
API_HOST=127.0.0.1
API_PORT=8125
DATASET_VERSION=2
EOF
  chown administrator:administrator "$APP_DIR/.env"
  chmod 600 "$APP_DIR/.env"
fi

echo "--> Creating PostgreSQL role & database (${DB_NAME})..."
sudo -u postgres psql -tc "SELECT 1 FROM pg_roles WHERE rolname='${DB_USER}'" | grep -q 1 || \
  sudo -u postgres psql -c "CREATE USER ${DB_USER} WITH PASSWORD '${DB_PASS}';"

sudo -u postgres psql -tc "SELECT 1 FROM pg_database WHERE datname='${DB_NAME}'" | grep -q 1 || \
  sudo -u postgres psql -c "CREATE DATABASE ${DB_NAME} OWNER ${DB_USER};"

sudo -u postgres psql -d "${DB_NAME}" -c "CREATE EXTENSION IF NOT EXISTS pg_trgm;"

echo "--> Installing Nginx site for sozlab.mabdullayev.dev..."
cp "$APP_DIR/deploy/nginx-sozlab.conf" /etc/nginx/sites-available/sozlab
ln -sf /etc/nginx/sites-available/sozlab /etc/nginx/sites-enabled/sozlab
nginx -t
systemctl reload nginx

echo "--> Installing & starting systemd service..."
cp "$APP_DIR/deploy/sozlab-api.service" /etc/systemd/system/sozlab-api.service
systemctl daemon-reload
systemctl enable sozlab-api
systemctl restart sozlab-api

echo "--> Importing vocabulary dataset into PostgreSQL..."
if [ -f "$APP_DIR/data/vocab_seed_10k.json" ]; then
  sudo -u administrator bash -c "cd '$APP_DIR' && set -a && source .env && set +a && PYTHONPATH=. .venv/bin/python scripts/import_to_postgres.py --input data/vocab_seed_10k.json"
fi

echo "--> Done! Check https://sozlab.mabdullayev.dev/api/v1/health"
