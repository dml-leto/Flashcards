#!/usr/bin/env bash
# Starts the local database from compose.yaml and waits until the healthcheck passes.
# Does nothing if the database is already running.
set -euo pipefail

cd "$(dirname "$0")/.."

if [[ ! -f .env ]]; then
    echo ".env not found: copy .env.example to .env and set your values" >&2
    exit 1
fi

docker compose up -d --wait
