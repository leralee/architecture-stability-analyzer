# Variant B (Improved Architecture)

Эта версия — рефакторинг Variant A:
- разорваны циклы между пакетами
- ослаблен `util` (без хаб-зависимостей)
- сокращены исходящие зависимости сервисного слоя
- логика распределена по слоям без обратных связей

Что изменено по коду:
- `com.demo.infra.ConnectionManager`: убрана зависимость от `BillingService`, оставлен только `DbClient`.
- `com.demo.service.BillingService`: убран вызов `AdminController` (разрыв service -> api).
- `com.demo.service.HealthCheckService`: больше не собирает `ConnectionManager(new BillingService())`.
- `com.demo.util.LegacyMapper`: превращен в локальный маппер `User -> String`, без зависимостей на другие пакеты.
- Добавлен `com.demo.util.UserIdValidator`: часть логики вынесена из сервиса в отдельный класс.

Используется как версия "После" для честного compare-эксперимента.
