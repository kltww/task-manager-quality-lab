# Исходное состояние стартового проекта (до исправлений)

Дата фиксации: 2026-12-15. Коммит стартового состояния: `301bc44`.

## Сборка и тесты

Команда: `mvn -B -ntp clean test` (JDK 21.0.13.1, Apache Maven 3.9.9).

- Выполнено модульных тестов: 11 (JUnit 5 / Surefire).
- Успешно: 9.
- Ошибок/падений: 2.
- Итог: `BUILD FAILURE`.

| Падающий тест | Причина |
|---|---|
| `TaskPriorityParserTest.wrapsOriginalParsingExceptionAsCause` | Ожидалось `InvalidTaskPriorityException`, но исключение не выброшено: пустой `catch` подменил некорректный приоритет `URGENT` значением `NORMAL`. |
| `TaskServiceTest.createRejectsNullOrBlankTitle` | При `title == null` ожидалось `InvalidTaskDataException`, фактически возник `NullPointerException` из-за некорректной проверки `title == ""`. |

Интеграционные тесты Failsafe на стартовом состоянии не запускались: сборка остановилась на падении модульных тестов.

## Статический анализ

Команда: `mvn -B -ntp -DskipTests clean compile checkstyle:checkstyle pmd:pmd spotbugs:spotbugs`.

| Инструмент | Нарушений | Детали |
|---|---:|---|
| Checkstyle | 1 | `TaskPriorityParser.java:7` — `MissingJavadocType`: отсутствует Javadoc класса. |
| PMD | 4 | `TaskPriorityParser.java:12` — `UseLocaleWithCaseConversions`; `TaskPriorityParser.java:13` — `EmptyCatchBlock`; `TaskService.java:35` — `UseEqualsToCompareStrings`; `TaskService.java:39` — `SystemPrintln`. |
| SpotBugs | 1 | `TaskService.java:35` — `ES_COMPARING_PARAMETER_STRING_WITH_EQ` (priority 1 / High). |

## Сохранённые отчёты

- `checkstyle-result.xml`, `reports/checkstyle.html`;
- `pmd.xml`, `reports/pmd.html`;
- `spotbugsXml.xml`.
