#!/bin/bash

set -euo pipefail

SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

update() {
    echo "Atualizando o ambiente Kubernetes..."
    echo

    echo "Atualizando secrets..."
    ./kubernetes/secrets/secrets.sh

    echo
    echo "Atualizando manifestos de deployments e services..."
    ./kubernetes/manifests/up.sh <<< "redis,backend,frontend,telegram,whatsapp,grafana,prometheus"

    echo
    echo "Atualizando ingress..."
    ./kubernetes/ingress/run.sh

    # echo "Atualizando gateway API..."
    # ./kubernetes/gateway/run.sh

    echo
    echo "Atualização do ambiente concluída."
}

update