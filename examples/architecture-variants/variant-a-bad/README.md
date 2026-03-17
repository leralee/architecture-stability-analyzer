# Variant A (Bad Architecture)

Эта версия специально содержит архитектурные проблемы:
- цикл между пакетами (`service` <-> `infra`, `service` <-> `api`, вовлечение `util`)
- перегруженный сервисный слой
- `util` как хаб (`LegacyMapper` тянет почти все пакеты)
- повышенная связанность и нестабильность

Ключевые проблемные места:
- `com.demo.infra.ConnectionManager` зависит от `com.demo.service.BillingService` (обратная связь infra -> service).
- `com.demo.service.BillingService` дергает `com.demo.api.AdminController` (service -> api).
- `com.demo.util.LegacyMapper` напрямую использует классы из `api`, `service`, `repo`, `infra`, `analytics` (хаб).

Используется как baseline "До" для сравнения.
