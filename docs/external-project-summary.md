# Краткий summary: внешний open-source проект

## Проект

- Название: **spring-projects/spring-petclinic**
- Тип: реальное Java веб-приложение (образцовый OSS-проект для Spring-стека)
- Источник: `https://github.com/spring-projects/spring-petclinic`
- Commit анализа: `edf4db28affcc4741c79850a3d95bc3f177b5ff9`

## Параметры анализа

- Уровень: `class`
- Узлов: **25**
- Ребер: **39**
- Циклов (SCC > 1): **0**
- ASI overall: **0.7198**
- Интерпретация уровня устойчивости: **высокая**

## Проблемные узлы (топ-3 по минимальному ASI)

1. `org.springframework.samples.petclinic.owner.PetController` — `0.3286`
2. `org.springframework.samples.petclinic.owner.VisitController` — `0.5143`
3. `org.springframework.samples.petclinic.vet.VetController` — `0.5143`

## Найденные паттерны (ключевые)

- `GOD_NODE`: 1 (выраженная концентрация ответственности в `PetController`)
- `EXCESSIVE_COUPLING`: 7 (повышенная исходящая связанность в ряде классов)

## Вывод

Результат показывает, что модель корректно работает не только на синтетическом A/B-demo, но и на реальном внешнем OSS-проекте:
- вычисляет метрики и ASI на реальной кодовой базе;
- локализует риск-концентрацию в конкретных классах (контроллеры/узлы с высокой связанностью);
- формирует интерпретируемые артефакты (`HTML`, `metrics.json`, `artifact.json`, `graph.dot`, `graph-risky.dot`) для воспроизводимой научной апробации.
