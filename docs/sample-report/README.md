# Sample Report

Каталог содержит пример артефактов, сгенерированных для A/B-эксперимента:
- `index.html`
- `metrics.json`
- `artifact.json`
- `graph.dot`
- `graph-risky.dot`
- `variants/before/*`
- `variants/after/*`
- `variants/compare/*`
  - в `variants/before` и `variants/after` дополнительно есть `artifact.json`, `graph.dot`, `graph-risky.dot`, `graph.svg`, `graph-risky.svg`

Для повторной генерации:

```bash
./scripts/run_analyzer.sh
cp -R reports/variant-a-baseline/report/* docs/sample-report/
```

Полноценный A/B эксперимент на двух реальных версиях архитектуры:

```bash
./scripts/run_variants_compare.sh
cp -R reports/variants-experiment/before/report/* docs/sample-report/variants/before/
cp -R reports/variants-experiment/after/report/* docs/sample-report/variants/after/
cp -R reports/variants-experiment/compare-report/* docs/sample-report/variants/compare/
```

Ключевой ожидаемый эффект в `variants/compare/compare.json`:
- `ASI` после > `ASI` до
- `cyclesAfter` < `cyclesBefore`
- `riskyNodesAfter` < `riskyNodesBefore`
- `maxCentralityAfter` < `maxCentralityBefore` (или меняется центральный узел)
- вывод: `Архитектура улучшилась`

Фактические значения текущего sample:
- `ASI`: `0.4010 -> 0.6671` (`+0.2661`)
- `cycles`: `1 -> 0` (`-1`)
- `risky nodes`: `6 -> 1` (`-5`)
- `max centrality`: `0.7500 -> 0.5000` (`-0.2500`)

Для объяснения «из чего сложился ASI» см. блок:
- `metrics.json -> asiExplanation`
- `artifact.json -> normalizedMetricsByNode` и `calculationMetadata`
