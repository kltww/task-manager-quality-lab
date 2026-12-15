# Лабораторная работа № 5: качество Java-кода, исключения и логирование

Учебный проект **Task Manager** (вариант 3): Java 21, Spring Boot 3.5.16, Maven, REST API `/api/tasks`, JUnit 5, Checkstyle, PMD, SpotBugs, SLF4J + Logback, GitHub Actions.

Выполнила: Белая Е. О., группа 472301.

## Что сделано

- зафиксировано исходное состояние стартового проекта и исходные отчёты анализаторов (`docs/reports/baseline/`);
- устранены учебные дефекты в `TaskPriorityParser` и `TaskService`;
- проверена цепочка причин `InvalidTaskPriorityException -> IllegalArgumentException`;
- подтверждены HTTP-коды 400/404 и единый формат `ApiError`;
- продемонстрированы JUL, SLF4J + Logback, MDC (`X-Request-Id`), файловый журнал и ротация `.gz`;
- локальный quality gate проходит без нарушений (`docs/reports/final/`);
- материалы и протокол выполнения находятся в каталоге `docs/`.

## Требования

- JDK 21 (Temurin 21.0.13.1+2);
- Apache Maven 3.8.9+ (проверено на 3.9.9);
- Git.

## Основные команды

```powershell
# Исходная диагностика (для истории)
mvn -B -ntp clean test
mvn -B -ntp -DskipTests clean compile checkstyle:checkstyle pmd:pmd spotbugs:spotbugs

# Итоговая строгая проверка
mvn -B -ntp -Pquality-gate clean verify

# Изолированная демонстрация JUL
mvn -B -ntp -DskipTests compile
java -cp target\classes by.edu.example.taskmanager.logging.JulLoggingDemo
```

## Запуск приложения и проверка REST API

```powershell
mvn spring-boot:run
```

В другом окне PowerShell:

```powershell
$json = '{"title":"Проверка качества","description":"Статический анализ","priority":"HIGH"}'
Invoke-RestMethod -Method Post -Uri 'http://localhost:8080/api/tasks' `
  -ContentType 'application/json; charset=utf-8' `
  -Body ([Text.Encoding]::UTF8.GetBytes($json))

(Invoke-WebRequest -Uri 'http://localhost:8080/api/tasks').Headers['X-Request-Id']

try {
  Invoke-RestMethod -Uri 'http://localhost:8080/api/tasks?priority=URGENT' `
    -Headers @{ 'X-Request-Id' = 'demo-req-400' } -ErrorAction Stop
} catch {
  $_.Exception.Response.StatusCode.value__
}

try {
  Invoke-RestMethod -Uri 'http://localhost:8080/api/tasks/999999' -ErrorAction Stop
} catch {
  $_.Exception.Response.StatusCode.value__
}
```

Ожидается: создание задачи с кириллицей возвращает 201 и `X-Request-Id`; `priority=URGENT` — HTTP 400 и `ApiError`; несуществующий id — HTTP 404.

## Логирование и ротация

Основной журнал: `logs/task-manager.log`; архивы: `logs/archive/`.
Настройки: `src/main/resources/logback-spring.xml` (переменные `LOG_DIR`, `APP_LOG_LEVEL`, `LOG_MAX_FILE_SIZE`).

Проверка ротации с уменьшенным порогом:

```powershell
$env:LOG_DIR = 'logs-lab'
$env:LOG_MAX_FILE_SIZE = '10KB'
$env:APP_LOG_LEVEL = 'DEBUG'
mvn spring-boot:run
```

После серии POST-запросов в `logs-lab/archive` появляются архивы `task-manager.*.log.gz`.
После проверки переменные окружения очищаются:

```powershell
Remove-Item Env:LOG_DIR, Env:LOG_MAX_FILE_SIZE, Env:APP_LOG_LEVEL -ErrorAction SilentlyContinue
```

## CI

Репозиторий: <https://github.com/kltww/task-manager-quality-lab>.

Workflow `.github/workflows/quality.yml` (`Java Quality Gate`) запускается на `windows-latest`, устанавливает Temurin JDK 21 и выполняет:

```powershell
mvn -B -ntp -Pquality-gate clean verify
```

Отчёты и результаты тестов публикуются артефактом `java-quality-reports` даже при падении проверки.

Проверенные сценарии:

- успешный прогон `main`: [run 49517964610](https://github.com/kltww/task-manager-quality-lab/actions/runs/49517964610) — `success`, артефакт `java-quality-reports` скачан;
- отрицательный прогон в ветке `feature/negative-gate-test` с временно возвращённым `System.out.println`: [run 49518450459](https://github.com/kltww/task-manager-quality-lab/actions/runs/49518450459) — `failure` на шаге quality gate (PMD `SystemPrintln`), артефакт с отчётом об ошибке опубликован;
- повторный прогон после удаления дефекта: [run 49518766915](https://github.com/kltww/task-manager-quality-lab/actions/runs/49518766915) — `success`.

Материалы и полный отчёт: `docs/ОТЧЕТ_ЛР5_Качество_Java.docx`, протокол: `docs/PROTOCOL.md`.
