# Протокол выполнения лабораторной работы

**Тема:** «Статический анализ и улучшение качества Java-кода: исключения и логгирование»

| Поле | Результат |
|---|---|
| ФИО / группа | Белая Е. О. / группа 472301, вариант 3 |
| Дата / рабочая станция | 15.12.2026 / Windows 11, локальная рабочая станция |
| Версия Java и вывод `java -version` | Eclipse Temurin 21.0.13.1+2 LTS (`openjdk version "21.0.13.1" 2026-10-20 LTS`) |
| Версия Maven и вывод `mvn -version` | Apache Maven 3.9.9, Java version 21.0.13.1 (Eclipse Adoptium), OS Windows 11 |
| Исходная ветка / Git commit | `main` / `301bc44` — импорт стартового проекта с намеренными дефектами |
| Количество обнаруженных нарушений Checkstyle | 1 (до исправления) → 0 (после исправления): `MissingJavadocType` в `TaskPriorityParser.java:7` |
| Количество обнаруженных замечаний PMD | 4 (до исправления) → 0 (после): `UseLocaleWithCaseConversions`, `EmptyCatchBlock`, `UseEqualsToCompareStrings`, `SystemPrintln` |
| Количество замечаний SpotBugs | 1 (до исправления) → 0 (после): `ES_COMPARING_PARAMETER_STRING_WITH_EQ` в `TaskService.java:35` |
| Три наиболее значимых дефекта и риск | 1) Пустой `catch` в `TaskPriorityParser.parse`: ошибка `IllegalArgumentException` подавляется, вместо исключения и HTTP 400 возвращается `NORMAL`; исходная причина теряется. 2) Сравнение `title == ""` и отсутствие проверки `null` в `TaskService.create`: `NullPointerException`/неверная валидация, риск HTTP 500 вместо 400. 3) `System.out.println` в `TaskService.create`: нет уровней, контекста запроса и управляемого file/rolling-вывода. |
| Исправления, внесённые в TaskService / TaskPriorityParser | `TaskPriorityParser`: добавлен Javadoc, `toUpperCase(Locale.ROOT)`, удалён пустой `catch`, `IllegalArgumentException` сохраняется как `cause` в `InvalidTaskPriorityException(rawValue, cause)`. `TaskService.create`: проверка `title == null || title.isBlank()`, выброс `InvalidTaskDataException`, удалён `System.out.println`, добавлено параметризованное `log.debug(...)`. |
| Проверка цепочки cause | `TaskPriorityParserTest.wrapsOriginalParsingExceptionAsCause`: для `"URGENT"` выброшено `InvalidTaskPriorityException`, `getCause() instanceof IllegalArgumentException == true`, `getSuppliedValue() == "URGENT"`. |
| Количество успешных / неуспешных unit tests | 11 успешных / 0 неуспешных (исходно: 9 успешных / 2 неуспешных) |
| Количество успешных / неуспешных integration tests | 5 успешных / 0 неуспешных (`TaskControllerIT`) |
| Путь к файлу журнала | `logs/task-manager.log` (пример сохранён в `docs/evidence/task-manager-log.txt`) |
| Параметры ротации и имя архива | `LOG_DIR=logs-lab`, `LOG_MAX_FILE_SIZE=10KB`, `APP_LOG_LEVEL=DEBUG`; создано 8 архивов `.gz`, например `logs-lab/archive/task-manager.2026-12-15.0.log.gz` (копия: `docs/evidence/rotation-archive-example.log.gz`) |
| X-Request-Id (пример) | `demo-req-400` — передан в запросе `GET /api/tasks?priority=URGENT`, возвращён в заголовке ответа HTTP 400 и записан в журнале; следующий запрос получил новый идентификатор `da06eb2d`, что подтверждает очистку MDC в `finally` |
| Ссылка на GitHub Actions Run / итоговый статус | Репозиторий: https://github.com/kltww/task-manager-quality-lab. Успешный прогон `main`: https://github.com/kltww/task-manager-quality-lab/actions/runs/49517964610 (`success`). Отрицательный прогон `feature/negative-gate-test` с `System.out.println`: https://github.com/kltww/task-manager-quality-lab/actions/runs/49518450459 (`failure`, PMD `SystemPrintln`). Повторный прогон после удаления дефекта: https://github.com/kltww/task-manager-quality-lab/actions/runs/49518766915 (`success`). |
| Выводы по сравнению JUL и SLF4J + Logback | JUL встроен в JDK и подходит для небольших утилит/изолированной демонстрации (`INFO`, `WARNING`, `SEVERE`, трассировка исключения), но уступает по гибкости настройки и маршрутизации. SLF4J — фасад, Logback — реализация; в приложении используются параметризованные сообщения `{}`, уровни `DEBUG/INFO/WARN/ERROR`, консольный и ротируемый файловый appender, MDC `requestId`, сжатые архивы `.gz`, `maxHistory=14` и `totalSizeCap=200MB`. |
| Подпись / комментарий преподавателя | |
