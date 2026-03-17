#!/usr/bin/env bash
set -euo pipefail

if [ "$#" -lt 2 ]; then
  echo "Использование: $0 <before-metrics.json> <after-metrics.json> [out-dir]"
  exit 1
fi

BEFORE="$1"
AFTER="$2"
PROJECT_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
OUT_DIR="${3:-$PROJECT_ROOT/reports/compare}"

mvn -f "$PROJECT_ROOT/pom.xml" -DskipTests package

java -jar "$PROJECT_ROOT/target/arch-analyzer.jar" \
  --compare-before "$BEFORE" \
  --compare-after "$AFTER" \
  --out "$OUT_DIR" \
  --format html,json

echo "Compare report generated: $OUT_DIR/compare-report/index.html"
