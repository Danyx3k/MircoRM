#!/usr/bin/env bash
set -euo pipefail
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
DOCKER_DIR="$(cd "$SCRIPT_DIR/.." && pwd)"
cd "$DOCKER_DIR"

if [[ -n "${AUTH0_DOMAIN:-}" ]] && [[ -z "${AUTH0_ISSUER_URI:-}" ]]; then
  d="$(echo "$AUTH0_DOMAIN" | sed 's/^[[:space:]]*//;s/[[:space:]]*$//')"
  if [[ "$d" =~ ^https?:// ]]; then
    if [[ "$d" != */ ]]; then
      export AUTH0_ISSUER_URI="${d}/"
    else
      export AUTH0_ISSUER_URI="$d"
    fi
  else
    d="${d#/}"
    export AUTH0_ISSUER_URI="https://${d}/"
  fi
fi

exec docker compose "$@"
