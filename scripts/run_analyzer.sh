#!/usr/bin/env bash
set -euo pipefail

PROJECT_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"

mvn -f "$PROJECT_ROOT/pom.xml" -DskipTests package

java -jar "$PROJECT_ROOT/target/arch-analyzer.jar" \
  --project "$PROJECT_ROOT/examples/tiny-demo-project" \
  --level package \
  --out "$PROJECT_ROOT/reports/tiny-demo" \
  --format html,json

echo "Report generated: $PROJECT_ROOT/reports/tiny-demo/report/index.html"
