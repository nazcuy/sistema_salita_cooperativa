#!/usr/bin/env bash
set -Eeuo pipefail

: "${POSTGRES_USER:?POSTGRES_USER no está definido}"
: "${POSTGRES_DB:?POSTGRES_DB no está definido}"
: "${APP_DB_USER:?APP_DB_USER no está definido}"
: "${APP_DB_PASSWORD:?APP_DB_PASSWORD no está definido}"

psql \
  --username "$POSTGRES_USER" \
  --dbname "$POSTGRES_DB" \
  --set=app_user="$APP_DB_USER" \
  --set=app_password="$APP_DB_PASSWORD" \
  --set=db_name="$POSTGRES_DB" \
  --set=ON_ERROR_STOP=1 <<'SQL'
CREATE ROLE :"app_user" LOGIN PASSWORD :'app_password';

CREATE EXTENSION IF NOT EXISTS postgis;

CREATE SCHEMA app AUTHORIZATION :"app_user";
GRANT CONNECT ON DATABASE :"db_name" TO :"app_user";
GRANT USAGE, CREATE ON SCHEMA app TO :"app_user";

ALTER DATABASE :"db_name" SET search_path TO app, public;
SQL
