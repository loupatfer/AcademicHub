#!/bin/bash

# Script para inicializar o Ollama com o modelo necessário
# Executar após o container do Ollama estar a correr

OLLAMA_HOST=${OLLAMA_HOST:-localhost}
OLLAMA_PORT=${OLLAMA_PORT:-11434}
MODEL=${OLLAMA_MODEL:-llama3.2:1b}

echo "Aguardando Ollama ficar disponível..."

# Esperar até o Ollama estar disponível
until curl -s "http://${OLLAMA_HOST}:${OLLAMA_PORT}/api/tags" > /dev/null 2>&1; do
    echo "Ollama ainda não disponível, aguardando..."
    sleep 5
done

echo "Ollama disponível!  A fazer pull do modelo ${MODEL}..."

# Fazer pull do modelo
curl -X POST "http://${OLLAMA_HOST}:${OLLAMA_PORT}/api/pull" \
    -H "Content-Type: application/json" \
    -d "{\"name\": \"${MODEL}\"}"

echo "Modelo ${MODEL} pronto para usar!"