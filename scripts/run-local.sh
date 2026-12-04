#!/usr/bin/env bash
# Runs the application locally against the Docker Compose database.
# Spring does not read .env itself, so the variables are exported before bootRun.
# Extra arguments go to Gradle, e.g. scripts/run-local.sh --debug-jvm
set -euo pipefail

cd "$(dirname "$0")/.."

# Also checks that .env exists.
scripts/start-database.sh

set -a
source .env
set +a

exec ./gradlew :card-bootstrap:bootRun "$@"
