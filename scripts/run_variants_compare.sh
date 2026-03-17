#!/usr/bin/env bash
set -euo pipefail

PROJECT_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
BAD_PROJECT="$PROJECT_ROOT/examples/architecture-variants/variant-a-bad"
GOOD_PROJECT="$PROJECT_ROOT/examples/architecture-variants/variant-b-good"
OUT_ROOT="${1:-$PROJECT_ROOT/reports/variants-experiment}"

mvn -f "$PROJECT_ROOT/pom.xml" -DskipTests package

java -jar "$PROJECT_ROOT/target/arch-analyzer.jar" \
  --project "$BAD_PROJECT" \
  --level package \
  --out "$OUT_ROOT/before" \
  --format html,json

java -jar "$PROJECT_ROOT/target/arch-analyzer.jar" \
  --project "$GOOD_PROJECT" \
  --level package \
  --out "$OUT_ROOT/after" \
  --format html,json

java -jar "$PROJECT_ROOT/target/arch-analyzer.jar" \
  --compare-before "$OUT_ROOT/before/report/metrics.json" \
  --compare-after "$OUT_ROOT/after/report/metrics.json" \
  --out "$OUT_ROOT" \
  --format html,json

echo "Before report:  $OUT_ROOT/before/report/index.html"
echo "After report:   $OUT_ROOT/after/report/index.html"
echo "Compare report: $OUT_ROOT/compare-report/index.html"
