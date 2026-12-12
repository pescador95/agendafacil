
#!/bin/bash

set -euo pipefail

SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"

AVAILABLE_SERVICES=(
    "backend"
    "frontend"
    "telegram"
    "whatsapp"
    "redis"
    "grafana"
    "prometheus"
    "otel"
    "loki"
    "tempo"
)

up() {
    IFS=',' read -ra SERVICES <<< "$1"

    for service in "${SERVICES[@]}"; do
        found=false

        for available_service in "${AVAILABLE_SERVICES[@]}"; do
            if [[ "$service" == "$available_service" ]]; then
                found=true

                echo "Subindo serviço: $service"

                if [[ "$service" == "whatsapp" ]]; then
                    kubectl apply -f "$SCRIPT_DIR/production/whatsapp-pvc.yaml"
                fi

                kubectl apply -f "$SCRIPT_DIR/production/${service}-deployment.yaml"
                kubectl apply -f "$SCRIPT_DIR/production/${service}-service.yaml"

                if [[ "$service" == "whatsapp" ]]; then
                    kubectl rollout status deployment/whatsapp-deployment
                fi

                break
            fi
        done

        if [[ "$found" == false ]]; then
            echo "Serviço '$service' não encontrado."
        fi
    done
}

echo "Serviços disponíveis: ${AVAILABLE_SERVICES[*]}"
echo "Informe os serviços separados por vírgula:"
read -r services

up "$services"
