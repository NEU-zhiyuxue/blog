#!/bin/sh
cd "$(dirname "$0")"
set -e
set -a
. ./.env
set +a
echo "listen ${SERVER_ADDRESS}:${SERVER_PORT}"
exec java -jar tech-blog-server-1.0.0.jar
