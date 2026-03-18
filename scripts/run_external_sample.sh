#!/usr/bin/env bash
set -euo pipefail

PROJECT_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
EXTERNAL_DIR="${1:-$PROJECT_ROOT/.external/spring-petclinic}"
OUT_DIR="${2:-$PROJECT_ROOT/reports/external-spring-petclinic-class}"
ANALYSIS_LEVEL="${3:-class}"

REPO_URL="https://github.com/spring-projects/spring-petclinic.git"
# Пин по commit для воспроизводимости результатов ВКР.
REPO_COMMIT="edf4db28affcc4741c79850a3d95bc3f177b5ff9"

if [ ! -d "$EXTERNAL_DIR/.git" ]; then
  mkdir -p "$EXTERNAL_DIR"
  git -C "$EXTERNAL_DIR" init
  git -C "$EXTERNAL_DIR" remote add origin "$REPO_URL"
fi

# Загружаем и фиксируемся на конкретном commit, чтобы результаты были воспроизводимыми.
# Если commit уже есть локально, fetch не нужен (полезно для оффлайн-повтора).
if git -C "$EXTERNAL_DIR" cat-file -e "${REPO_COMMIT}^{commit}" 2>/dev/null; then
  echo "Используется локальный commit: $REPO_COMMIT"
else
  git -C "$EXTERNAL_DIR" fetch --depth 1 origin "$REPO_COMMIT"
fi
git -C "$EXTERNAL_DIR" checkout --detach -q "$REPO_COMMIT"

mvn -f "$PROJECT_ROOT/pom.xml" -DskipTests package

java -jar "$PROJECT_ROOT/target/arch-analyzer.jar" \
  --project "$EXTERNAL_DIR" \
  --level "$ANALYSIS_LEVEL" \
  --out "$OUT_DIR" \
  --format html,json

REPORT_DIR="$OUT_DIR/report"
PACKAGE_PREFIX_TO_TRIM="org.springframework.samples.petclinic."

# Для удобства визуализации в external-кейсе сокращаем длинный пакетный префикс
# только в DOT-файлах (на метрики и расчет ASI это не влияет).
for DOT_FILE in "$REPORT_DIR/graph.dot" "$REPORT_DIR/graph-risky.dot"; do
  if [ -f "$DOT_FILE" ]; then
    TMP_FILE="${DOT_FILE}.tmp"
    awk -v prefix="$PACKAGE_PREFIX_TO_TRIM" '{ gsub(prefix, ""); print }' "$DOT_FILE" > "$TMP_FILE"
    mv "$TMP_FILE" "$DOT_FILE"
  fi
done

if command -v dot >/dev/null 2>&1; then
  dot -Tsvg "$REPORT_DIR/graph.dot" -o "$REPORT_DIR/graph.svg"
  dot -Tsvg "$REPORT_DIR/graph-risky.dot" -o "$REPORT_DIR/graph-risky.svg"
else
  echo "Предупреждение: команда 'dot' не найдена, SVG не сгенерированы." >&2
fi

echo "Внешний проект: $REPO_URL"
echo "Commit: $REPO_COMMIT"
echo "Отчет: $OUT_DIR/report/index.html"
echo "Метрики: $OUT_DIR/report/metrics.json"
echo "DOT: $OUT_DIR/report/graph.dot"
echo "Риск-граф DOT: $OUT_DIR/report/graph-risky.dot"
if command -v dot >/dev/null 2>&1; then
  echo "Graph SVG: $OUT_DIR/report/graph.svg"
  echo "Risky graph SVG: $OUT_DIR/report/graph-risky.svg"
fi
