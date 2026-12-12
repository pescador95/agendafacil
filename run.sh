#!/bin/bash

set -euo pipefail

SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

run() {
    echo "Iniciando ambiente Kubernetes..."

    make teardown
    make ingress

    ./kubernetes/secrets/secrets.sh

    ./kubernetes/manifests/up.sh <<< "redis,backend,frontend,telegram,whatsapp,grafana,prometheus,loki,otel,tempo"

    ./kubernetes/ingress/run.sh
    # ./kubernetes/gateway/run.sh
}

run