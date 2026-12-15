# Итоговое состояние после исправлений

Дата проверки: 2026-12-15. Окружение: Eclipse Temurin JDK 21.0.13.1, Apache Maven 3.9.9.

## Quality Gate

Команда: `mvn -B -ntp -Pquality-gate clean verify`.

| Проверка | Результат |
|---|---|
| Модульные тесты Surefire | 11 из 11 успешно |
| Интеграционные тесты Failsafe (`TaskControllerIT`) | 5 из 5 успешно |
| Checkstyle | 0 нарушений |
| PMD | 0 нарушений |
| SpotBugs | 0 замечаний (`BugInstance size is 0`, `Error size is 0`) |
| Итог Maven | `BUILD SUCCESS` |

## Ключевые исправления

- `TaskPriorityParser`: добавлен Javadoc, используется `toUpperCase(Locale.ROOT)`, пустой `catch` удалён; `IllegalArgumentException` сохраняется как `cause` в `InvalidTaskPriorityException`.
- `TaskService.create`: проверка `title == null || title.isBlank()`, удалён `System.out.println`, добавлено параметризованное SLF4J-сообщение уровня DEBUG.
- `ApiExceptionHandler`, `logback-spring.xml`, `RequestCorrelationFilter`, `JulLoggingDemo` проверены в работе: доменные ошибки дают 400/404, неожиданные — 500 с записью трассировки в журнал; MDC очищается в `finally`; настроены консольный и ротируемый файловый appender.

## Сохранённые отчёты

- `checkstyle-result.xml`, `reports/checkstyle.html`;
- `pmd.xml`, `reports/pmd.html`;
- `spotbugsXml.xml`;
- `surefire-reports/`, `failsafe-reports/`.
