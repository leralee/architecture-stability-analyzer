# External Sample Report

Артефакты baseline-анализа внешнего OSS-проекта:
- Проект: `spring-projects/spring-petclinic`
- Commit: `edf4db28affcc4741c79850a3d95bc3f177b5ff9`
- Уровень анализа: `class`

Файлы:
- `index.html`
- `metrics.json`
- `artifact.json`
- `graph.dot`
- `graph-risky.dot`
- `graph.svg`
- `graph-risky.svg`

Повторная генерация:

```bash
./scripts/run_external_sample.sh
cp -R reports/external-spring-petclinic-class/report/* docs/external-sample-report/
```
