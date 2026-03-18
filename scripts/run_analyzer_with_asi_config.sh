#!/usr/bin/env bash
set -euo pipefail

PROJECT_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
PROJECT_PATH="${1:-$PROJECT_ROOT/examples/architecture-variants/variant-a-bad}"
ASI_CONFIG_PATH="${2:-$PROJECT_ROOT/configs/asi-config-cycles-priority.yaml}"
OUT_PATH="${3:-$PROJECT_ROOT/reports/variant-a-with-asi-config}"
LEVEL="${4:-package}"

if [ ! -f "$ASI_CONFIG_PATH" ]; then
  echo "Ошибка: ASI-конфиг не найден: $ASI_CONFIG_PATH"
  exit 1
fi

mvn -f "$PROJECT_ROOT/pom.xml" -DskipTests package

java -jar "$PROJECT_ROOT/target/arch-analyzer.jar" \
  --project "$PROJECT_PATH" \
  --level "$LEVEL" \
  --out "$OUT_PATH" \
  --format html,json \
  --asi-config "$ASI_CONFIG_PATH"

echo "Анализ выполнен с пользовательским ASI-конфигом."
echo "Проект: $PROJECT_PATH"
echo "ASI-конфиг: $ASI_CONFIG_PATH"
echo "Отчет: $OUT_PATH/report/index.html"
echo "Метрики: $OUT_PATH/report/metrics.json"
echo "Артефакт: $OUT_PATH/report/artifact.json"
