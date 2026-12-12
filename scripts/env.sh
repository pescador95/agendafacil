#!/bin/bash

FILE="exported_variables.txt"

detect_os() {
    case "$(uname -s)" in
        MINGW*|MSYS*|CYGWIN*)
            echo "windows"
            ;;
        Linux*)
            echo "linux"
            ;;
        Darwin*)
            echo "macos"
            ;;
        *)
            echo "unknown"
            ;;
    esac
}

export_variables() {
    echo "Exportando variáveis de ambiente..."

    vars=(
        API_KEY
        DATABASE_USER
        DATABASE_PASSWORD
        DATABASE_URL
        DATABASE_RELEASE
        DATABASE_TEST
        EMAIL_PWD
        EMAIL_USER
        QUARKUS_BASEURL
        QUARKUS_PORT
        TELEGRAM_TOKEN
        TELEGRAM_RELEASE_TOKEN
        REDIS_BASEURL
        AGENDAFACIL_URL
        VITE_API_BASE_URL
    )

    > "$FILE"

    for var in "${vars[@]}"; do
        value="${!var}"
        [[ -n "$value" ]] && printf '%s=%s\n' "$var" "$value" >> "$FILE"
    done

    echo "Variáveis exportadas para '$FILE'."
}

import_windows_variables() {
    if [[ ! -f "$FILE" ]]; then
        echo "Arquivo '$FILE' não encontrado."
        return 1
    fi

    echo "Importando variáveis para o Windows..."

    while IFS='=' read -r var_name var_value; do
        [[ -z "$var_name" ]] && continue

        setx "$var_name" "$var_value" > /dev/null

        export "$var_name=$var_value"
    done < "$FILE"

    echo "Variáveis importadas com sucesso."
    echo "Abra um novo terminal para que o Windows reconheça todas as alterações."
}

import_unix_variables() {
    if [[ ! -f "$FILE" ]]; then
        echo "Arquivo '$FILE' não encontrado."
        return 1
    fi

    echo "Importando variáveis..."

    set -a
    source "$FILE"
    set +a

    echo "Variáveis importadas com sucesso."
}

read -p "Digite 1 para exportar ou 2 para importar: " choice

case "$choice" in
    1)
        export_variables
        ;;
    2)
        OS=$(detect_os)

        case "$OS" in
            windows)
                import_windows_variables
                ;;
            linux|macos)
                import_unix_variables
                ;;
            *)
                echo "Sistema operacional não suportado."
                ;;
        esac
        ;;
    *)
        echo "Escolha inválida."
        ;;
esac