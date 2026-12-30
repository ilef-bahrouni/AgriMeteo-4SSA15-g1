#!/bin/sh
# Genere le jar de chaque service (tests compris).
set -e
cd "$(dirname "$0")/Backend"
for service in */pom.xml; do
  dir=$(dirname "$service")
  echo "=== $dir ==="
  (cd "$dir" && sh ./mvnw -B -q clean package)
done
echo "Tous les jars sont prets."
