#!/usr/bin/env bash
set -euo pipefail

COMPOSE_FILE=${1:-docker-compose.yml}
TAR_FILE=${2:-assetfixed-multi-images.tar}

echo "Loading images from ${TAR_FILE} ..."
docker load -i "${TAR_FILE}"

echo "Starting services with ${COMPOSE_FILE} ..."
docker compose -f "${COMPOSE_FILE}" up -d

echo "Done. Access via: http://<SERVER_IP>:8081/asset/"
