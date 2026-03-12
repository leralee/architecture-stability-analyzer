# Tiny Demo Project

Мини-проект для демонстрации деградационных паттернов:
- цикл между пакетами `service` и `infra`
- централизованный `LegacyMapper` (god class)
- повышенная связность в слое сервисов

Проект используется как вход для анализатора:

```bash
java -jar target/arch-analyzer.jar \
  --project examples/tiny-demo-project \
  --level class \
  --out reports/tiny-demo \
  --format html,json
```
