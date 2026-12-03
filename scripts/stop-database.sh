#!/usr/bin/env bash
# Stops the local database container. Data stays in the volume, the next start is fast.
set -euo pipefail

cd "$(dirname "$0")/.."

docker compose stop
