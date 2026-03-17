#!/usr/bin/env bash
set -euo pipefail

PROJECT_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
PROJECT_PATH="$PROJECT_ROOT/examples/architecture-variants/variant-a-bad"
OUT_PATH="$PROJECT_ROOT/reports/variant-a-baseline"

mvn -f "$PROJECT_ROOT/pom.xml" -DskipTests package

java -jar "$PROJECT_ROOT/target/arch-analyzer.jar" \
  --project "$PROJECT_PATH" \
  --level package \
  --out "$OUT_PATH" \
  --format html,json

echo "Отчет сгенерирован: $OUT_PATH/report/index.html"
