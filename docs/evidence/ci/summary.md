# Проверка CI Quality Gate в GitHub Actions

Репозиторий: <https://github.com/kltww/task-manager-quality-lab>
Workflow: `.github/workflows/quality.yml` — `Java Quality Gate`, runner `windows-latest`, Temurin JDK 21, Maven cache.

| Сценарий | Ветка / коммит | Run | Статус | Артефакт |
|---|---|---|---|---|
| Успешный Gate | `main`, коммит с исправлениями | [49517964610](https://github.com/kltww/task-manager-quality-lab/actions/runs/49517964610) | `success` | `java-quality-reports`, 544 300 байт; скачан в `java-quality-reports-main-run-49517964610.zip` |
| Отрицательный сценарий | `feature/negative-gate-test`, `b8445d4` | [49518450459](https://github.com/kltww/task-manager-quality-lab/actions/runs/49518450459) | `failure` | `java-quality-reports`, 541 983 байт; скачан в `java-quality-reports-negative-run-49518450459.zip` |
| Восстановление после удаления дефекта | `feature/negative-gate-test`, `e32dfc8` | [49518766915](https://github.com/kltww/task-manager-quality-lab/actions/runs/49518766915) | `success` | `java-quality-reports` |

## Отрицательный сценарий

В `TaskService.create` временно добавлена строка:

```java
System.out.println("negative gate test");
```

Шаг `Run unit tests, integration tests and quality gate` завершился ошибкой:

```text
[INFO] Tests run: 11, Failures: 0, Errors: 0, Skipped: 0
[INFO] Tests run: 5, Failures: 0, Errors: 0, Skipped: 0
[INFO] You have 0 Checkstyle violations.
[WARNING] PMD Failure: by.edu.example.taskmanager.service.TaskService:39 Rule:SystemPrintln Priority:2 Usage of System.out/err.
[INFO] BUILD FAILURE
```

Шаг `Upload quality and test reports` выполнился с `if: always()`, поэтому артефакт `java-quality-reports` с `pmd.xml`, содержащим нарушение `SystemPrintln`, был опубликован и скачан.

## Успешный сценарий

```text
[INFO] Tests run: 11, Failures: 0, Errors: 0, Skipped: 0
[INFO] Tests run: 5, Failures: 0, Errors: 0, Skipped: 0
[INFO] You have 0 Checkstyle violations.
[INFO] BugInstance size is 0
[INFO] BUILD SUCCESS
```

Артефакт `java-quality-reports` содержит `checkstyle-result.xml`, `pmd.xml`, `spotbugsXml.xml`, HTML-отчёты, Surefire/Failsafe-отчёты и JaCoCo-отчёт (в CI: 77,6 % инструкций, 66,7 % ветвей).

Сохранённые доказательства:

- `main-run-49517964610-quality-gate-step.txt` — лог шага Maven успешного запуска;
- `negative-quality-gate-step.txt` — лог шага Maven отрицательного запуска;
- `feature-fixed-quality-gate-step.txt` — лог шага Maven после удаления дефекта;
- `java-quality-reports-main-run-49517964610.zip` — скачанный артефакт успешного запуска;
- `java-quality-reports-negative-run-49518450459.zip` — скачанный артефакт отрицательного запуска.
