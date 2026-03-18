# Architecture Stability Analyzer (Java)

Инструмент: **«Модель оценки архитектурной устойчивости Java-приложений на основе анализа структурных зависимостей»**.

## Что делает
- Статически анализирует Java-исходники (`src/main/java`, опционально `src/test/java`).
- Строит граф структурных зависимостей на уровне классов или пакетов.
- Считает метрики (fan-in/fan-out, Ca/Ce, instability, centrality, SCC cycles).
- Вычисляет интегральный индекс устойчивости **ASI**.
- Находит деградационные паттерны (циклы, god node, hub dependency, excessive coupling).
- Генерирует отчеты:
  - `report/index.html`
  - `report/metrics.json`
  - `report/artifact.json` (машиночитаемый артефакт для экспериментов)
  - `report/graph.dot`
  - `report/graph-risky.dot` (риск-ориентированный граф с цветовыми акцентами)
- В `metrics.json` экспортирует explainability ASI:
  - исходные метрики;
  - нормализованные значения;
  - веса;
  - вклад каждого компонента в ASI (per-node и overall).
- В HTML-отчете показывает интерпретацию уровня устойчивости:
  - `0.0-0.3` — низкая;
  - `0.3-0.6` — средняя;
  - `0.6-1.0` — высокая.
- Генерирует compare-отчет До/После:
  - `compare-report/index.html`
  - `compare-report/compare.json`

## Быстрый старт

```bash
mvn -DskipTests package
java -jar target/arch-analyzer.jar \
  --project examples/architecture-variants/variant-a-bad \
  --level package \
  --out reports/variant-a-baseline \
  --format html,json
```

Или одной командой:

```bash
./scripts/run_analyzer.sh
```

## Эксперимент чувствительности (реальные версии A/B)

В репозитории есть две версии одного демо-проекта:
- `examples/architecture-variants/variant-a-bad` — ухудшенная архитектура
- `examples/architecture-variants/variant-b-good` — улучшенная архитектура

Запуск полного сценария (до/после + compare):

```bash
./scripts/run_variants_compare.sh
```

Результат:
- `reports/variants-experiment/before/report/index.html`
- `reports/variants-experiment/after/report/index.html`
- `reports/variants-experiment/compare-report/index.html`

Типичный результат compare:
- `ASI`: `0.4010 -> 0.6671` (`+0.2661`)
- `cycles`: `1 -> 0` (`-1`)
- `risky nodes`: `6 -> 1` (`-5`)
- `max centrality`: `0.7500 -> 0.5000` (`-0.2500`)
- вывод: `Архитектура улучшилась`

## CLI

```text
java -jar target/arch-analyzer.jar \
  --project <path> \
  --level package|class \
  --out <dir> \
  [--format html,json] \
  [--exclude <regex>] \
  [--max-depth N] \
  [--include-tests] \
  [--asi-config <path-to-yaml-or-json>]
```

## Compare-report (чувствительность модели)

```text
java -jar target/arch-analyzer.jar \
  --compare-before <before-metrics.json> \
  --compare-after <after-metrics.json> \
  --out <dir> \
  [--format html,json]
```

Скрипт для удобства:

```bash
./scripts/run_compare_report.sh <before-metrics.json> <after-metrics.json> [out-dir]
```

Что показывает compare-report:
- ASI до/после и дельта
- число циклов до/после и дельта
- число рискованных узлов до/после и дельта
- изменение centrality (max centrality и центральный узел)
- топ рискованных узлов до/после
- итог: “архитектура улучшилась / ухудшилась / без значимых изменений”

## Конфиг весов ASI (пример)

```yaml
weights:
  instability: 0.30
  cycles: 0.30
  centrality: 0.20
  coupling: 0.20
```

## Структура репозитория
- `src/main/java/com/leralee/archanalyzer/*` — основной код анализатора
- `src/test/java/com/leralee/archanalyzer/*` — unit-тесты
- `examples/architecture-variants/variant-a-bad` — версия с деградационными паттернами (baseline До)
- `examples/architecture-variants/variant-b-good` — улучшенная версия (После)
- `docs/thesis-materials.md` — модель, формулы, ограничения
- `docs/experiment-plan.md` — план апробации на open-source проектах
- `docs/sample-report` — примерные артефакты отчета
- `scripts/run_analyzer.sh` — скрипт одиночного запуска на Variant A
- `scripts/run_compare_report.sh` — скрипт compare-отчета
- `scripts/run_variants_compare.sh` — скрипт эксперимента A/B
- `reports/` — каталог для генерируемых отчетов (игнорируется git)

## Ограничения текущей версии
- MVP-разрешение типов ориентировано на внутренние классы проекта.
- Основной фокус — зависимости типов (imports, сигнатуры, extends/implements, new).
- Для продвинутого разрешения внешних типов можно добавить JavaParser SymbolSolver.
