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
  - `report/graph.dot`

## Быстрый старт

```bash
mvn -DskipTests package
java -jar target/arch-analyzer.jar \
  --project examples/tiny-demo-project \
  --level package \
  --out reports/tiny-demo \
  --format html,json
```

Или одной командой:

```bash
./scripts/run_analyzer.sh
```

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
- `examples/tiny-demo-project` — демонстрационный Java-проект
- `docs/thesis-materials.md` — модель, формулы, ограничения
- `docs/experiment-plan.md` — план апробации на open-source проектах
- `docs/sample-report` — примерные артефакты отчета
- `scripts/run_analyzer.sh` — скрипт запуска
- `reports/` — каталог для генерируемых отчетов (игнорируется git)

## Ограничения текущей версии
- MVP-разрешение типов ориентировано на внутренние классы проекта.
- Основной фокус — зависимости типов (imports, сигнатуры, extends/implements, new).
- Для продвинутого разрешения внешних типов можно добавить JavaParser SymbolSolver.
