#!/usr/bin/env bash
set -euo pipefail
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
DOCKER_DIR="$(cd "$SCRIPT_DIR/.." && pwd)"
REPO_ROOT="$(cd "$SCRIPT_DIR/../.." && pwd)"

if [[ -f "$DOCKER_DIR/infisical.run.env" ]]; then
  set -a
  # shellcheck source=/dev/null
  source "$DOCKER_DIR/infisical.run.env"
  set +a
fi

export INFISICAL_ENV="${INFISICAL_ENV:-dev}"
export INFISICAL_SECRET_PATH="${INFISICAL_SECRET_PATH:-/microrm/docker}"

cd "$REPO_ROOT"
exec infisical run --env "$INFISICAL_ENV" --path "$INFISICAL_SECRET_PATH" -- bash "$SCRIPT_DIR/run-compose.sh" "$@"
