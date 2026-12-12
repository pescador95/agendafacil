#!/bin/bash

set -u

LOG_FILE="update-deps-force.log"

PROJECTS=(
    "core"
    "telegram"
    "whatsapp"
    "frontend"
)

exec > >(tee -a "$LOG_FILE") 2>&1

for PROJECT in "${PROJECTS[@]}"; do
    echo ""
    echo "========================================"
    echo " Atualizando: $PROJECT"
    echo "========================================"

    if [ ! -d "$PROJECT" ]; then
        echo "ERRO: diretório '$PROJECT' não encontrado."
        continue
    fi

    cd "$PROJECT" || exit 1

    echo "Executando npm audit..."
    npm audit > /tmp/npm-audit.log 2>&1
    cat /tmp/npm-audit.log >> "../$LOG_FILE"

    echo "Executando npm audit fix..."
    npm audit fix --force > /tmp/npm-audit-fix.log 2>&1
    cat /tmp/npm-audit-fix.log >> "../$LOG_FILE"

    echo "Removendo node_modules..."
    rm -rf node_modules

    echo "Executando npm ci..."
    npm ci > /tmp/npm-ci.log 2>&1
    cat /tmp/npm-ci.log >> "../$LOG_FILE"

    cd ..
done

echo ""
echo "========================================"
echo " Processo concluído."
echo " Log: $LOG_FILE"
echo "========================================"