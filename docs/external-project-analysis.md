# Анализ внешнего open-source проекта

## Кандидаты и выбор

Для дополнительной апробации рассматривались 3 публичных Java-проекта:

1. **spring-projects/spring-petclinic**
- Плюсы: популярный реальный бизнес-кейс, понятная слоистая структура, Java + Maven, быстро анализируется.
- Минусы: по package-level граф относительно компактный.

2. **google/gson**
- Плюсы: очень известная Java-библиотека, стабильная структура, быстрый анализ.
- Минусы: библиотечная архитектура, менее “бизнесовая” структура слоев.

3. **apache/commons-lang**
- Плюсы: зрелый OSS, много кода и зависимостей типов, хорошая репутация.
- Минусы: более утилитарный характер, структура менее наглядна для архитектурного рассказа в презентации.

### Выбранный проект

**spring-projects/spring-petclinic** как лучший баланс:
- доступность: публичный GitHub-репозиторий;
- воспроизводимость: запуск на фиксированном commit;
- пригодность: есть контроллеры/модели/репозитории/конфигурация;
- нетривиальность: достаточно структурных зависимостей для метрик и паттернов.

---

## Репозиторий и фиксированная версия

- Репозиторий: `https://github.com/spring-projects/spring-petclinic.git`
- Зафиксированный commit: `edf4db28affcc4741c79850a3d95bc3f177b5ff9`

---

## Как запустить анализ

Из корня проекта:

```bash
./scripts/run_external_sample.sh
```

Скрипт делает:
1. shallow-fetch внешнего репозитория в `.external/spring-petclinic` на фиксированный commit;
2. сборку анализатора;
3. запуск анализа (`level=class`) и генерацию отчета.

Можно передать свои пути/параметры:

```bash
./scripts/run_external_sample.sh <external-dir> <out-dir> <class|package>
```

---

## Где смотреть результат

После запуска:
- `reports/external-spring-petclinic-class/report/index.html`
- `reports/external-spring-petclinic-class/report/metrics.json`
- `reports/external-spring-petclinic-class/report/artifact.json`
- `reports/external-spring-petclinic-class/report/graph.dot`
- `reports/external-spring-petclinic-class/report/graph-risky.dot`
