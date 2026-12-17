# План реализации Lull («Затишье»)

Обновлять этот файл при изменении архитектуры, версий или объёма работ. Текущий прогресс — `docs/STATUS.md`.

## 1. Цель

Полный Android-проект с нуля в текущей папке: планировщик режима звука — телефон автоматически переводится в вибрацию и обратно по правилам пользователя (дни недели + время начала и конца вибрации).

Требования: minSdk 26, targetSdk/compileSdk 36, Kotlin + Jetpack Compose, AlarmManager с точными будильниками, восстановление после перезагрузки (`BOOT_COMPLETED`), доступ к политике DND с баннером-подсказкой, хранение в Room, полный CRUD правил, документированное поведение пересечения правил.

## 2. Ключевые решения

| Решение | Значение |
|---|---|
| Планирование | Один «следующий переход» на все правила (request code 1001). В момент срабатывания режим пересчитывается заново, extras не доверяются. |
| Пересечение правил | Объединение окон: вибрация, пока активно хотя бы одно окно. |
| Ручные изменения звука | Перезаписываются на ближайшей границе. |
| Ночные окна | `start <= end` — окно в тот же день; `start > end` — через полночь до следующего дня; `start == end` — запрещено валидацией. |
| Восстановление | Boot → resync(true); TIME_SET / TIMEZONE_CHANGED / MY_PACKAGE_REPLACED → resync(true); init ViewModel → resync(false) (самовосстановление без принудительного переключения). |
| Точные будильники | `setExactAndAllowWhileIdle` при `SDK < 31 || canScheduleExactAlarms()`, иначе / при `SecurityException` — `setWindow` с окном 10 минут. Нет границы → cancel. |
| DND | `NotificationManager.isNotificationPolicyAccessGranted`; фильтры DND не трогаем. `apply()` возвращает `ApplyResult { OK, NO_DND_ACCESS, ERROR }`. |
| Вибрация при звонке | При применении VIBRATE дополнительно выставляется `Settings.System.VIBRATE_WHEN_RINGING = 1` (требуется `WRITE_SETTINGS` — «Изменение системных настроек», баннер в списке); прежнее значение запоминается в SharedPreferences и восстанавливается при NORMAL. Без этой настройки в режиме вибрации звонок идёт без вибрации. |
| DI | Ручной `AppContainer` в `Application`, без Hilt. |
| java.time | Доступен с API 26, desugaring не нужен. |
| Релиз | R8: `isMinifyEnabled = true` + `isShrinkResources = true` (приложение должно быть небольшим по размеру; Compose/Room несут свои R8-правила). |
| Название | «Затишье» (RU-рынок) / **Lull** (международное; «a lull» — затишье, пауза покоя). Слоган: «Тишина по расписанию» / "Quiet on schedule". Окна правил — «затишья» / "Lulls". Техническое имя проекта Lull, пакет-заглушка `com.example.lull` (заменить на доменный перед публикацией). |

## 3. Версии

Gradle wrapper 8.11.1 · AGP 8.9.2 · Kotlin 2.1.0 · KSP 2.1.0-1.0.29 · Compose BOM 2025.01.00 · activity-compose 1.9.3 · lifecycle 2.8.7 · navigation-compose 2.8.5 · Room 2.6.1 · core-ktx 1.15.0. Иконки — только `material-icons-core` (транзитивно с material3); `material-icons-extended` НЕ подключать — приложение должно быть небольшим по размеру.

Все версии — через `gradle/libs.versions.toml`. JDK 17: `kotlin { compilerOptions { jvmTarget.set(JvmTarget.JVM_17) } }`; при ошибке — fallback `kotlinOptions { jvmTarget = "17" }`.

## 4. Модель данных

- Domain: `ScheduleRule(id: Long, name: String, days: Set<DayOfWeek>, vibrateStart: LocalTime, vibrateEnd: LocalTime, enabled: Boolean)`.
- Room `RuleEntity(id, name, days: String "1,3,5" (ISO, Пн=1..Вс=7), startTimeMinutes, endTimeMinutes, enabled)`; мапперы `toDomain()` / `fromDomain()` в companion.
- `RuleDao`: `observeAll(): Flow`, `getEnabledOnce()`, `getById()`, upsert (`REPLACE`), `delete`.
- БД `lull.db`, имя `lull`.

## 5. Логика расписания (`domain/SchedulingLogic.kt`)

- `windowForAnchor(rule, anchor: LocalDate, zone)` — окно правила для даты-якоря (учёт перехода через полночь).
- `isCovered(rules, t: ZonedDateTime)` — якоря `t.date` и `t.date.minusDays(1)` (для ночных окон).
- `nextBoundary(rules, from)` — перебор якорей offset -1..8 дней (якорь -1 нужен для конца активного ночного окна, начавшегося вчера), минимум по границам `> from`.
- `desiredMode(rules, now)` — `VIBRATE`, если покрыто, иначе `NORMAL`.
- `RingerMode` enum: `VIBRATE`, `NORMAL`.

## 6. Компоненты

- `ScheduleCoordinator.resync(applyCoveredModeNow)` — читает включённые правила, при покрытии и `apply=true` применяет VIBRATE (иначе режим не трогать), ставит следующий будильник или отменяет. `handleAlarm()` — применяется `desiredMode` (обе стороны перехода), затем ставится следующий будильник. UI-изменения правил (save/delete/toggle в `RulesViewModel`) тоже вызывают `handleAlarm()` — режим сразу приводится к новому расписанию и перепланируется будильник.
- `AlarmScheduler` — PendingIntent на `AlarmReceiver`, action `ACTION_HANDLE_TRANSITION`, request code 1001.
- `AlarmReceiver` / `BootReceiver` — `exported="false"`, `goAsync()` + `CoroutineScope(SupervisorJob() + Dispatchers.Default)`, `pendingResult.finish()` в `finally`. Фильтры Boot: `BOOT_COMPLETED`, `TIME_SET`, `TIMEZONE_CHANGED`, `MY_PACKAGE_REPLACED`.
- `RingerModeController` — `audioManager.ringerMode = RINGER_MODE_VIBRATE / NORMAL` при наличии DND-доступа.

## 7. UI

- NavHost: `"list"` и `"edit/{ruleId}"` (0 = новое правило).
- Список: TopAppBar, FAB «добавить», баннеры разрешений:
  - DND не выдан → `Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS`;
  - изменение системных настроек (`WRITE_SETTINGS`) не выдано → `Settings.ACTION_MANAGE_WRITE_SETTINGS` с `Uri.parse("package:...")`;
  - точные будильники (API 31+) → `Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM` c `Uri.parse("package:...")`; все интенты с `FLAG_ACTIVITY_NEW_TASK`.
- Карточки правил: имя, дни, «22:00 – 07:00», Switch, Delete, тап → редактирование. Карточка-пояснение про пересечения.
- Редактирование: имя, `FlowRow` из FilterChip дней (Пн..Вс), Material3 `TimePicker` в `AlertDialog` (24-часовой формат), Switch, валидация (дни не пустые, start ≠ end), подтверждение удаления, сохранение — IconButton Check в TopAppBar.

## 8. Манифест и ресурсы

- Разрешения: `RECEIVE_BOOT_COMPLETED`, `SCHEDULE_EXACT_ALARM`, `VIBRATE`, `ACCESS_NOTIFICATION_POLICY` (без последнего приложение не появляется в системном списке «Доступ к режиму „Не беспокоить“» и не может получить DND-доступ), `WRITE_SETTINGS` (для «Вибрация при звонке», выдаётся вручную в «Изменение системных настроек»).
- Тема: parent `android:Theme.Material.Light.NoActionBar` (+ `values-night` без Light).
- Строки локализованы: `values/strings.xml` — английский по умолчанию (`app_name` = "Lull", слоган "Quiet on schedule"), `values-ru/strings.xml` — русский (`app_name` = «Затишье»).
- Иконка: adaptive (mipmap-anydpi-v26), vector foreground — path материальной иконки `vibration` (scale 2.75, translate 21), фон `#4F46E5`, monochrome.
- `backup_rules.xml` / `data_extraction_rules.xml` — пустые.

## 9. Файловое дерево (цель)

```
settings.gradle.kts, build.gradle.kts, gradle.properties, .gitignore, README.md
gradle/libs.versions.toml
gradle/wrapper/gradle-wrapper.properties (+ .jar), gradlew, gradlew.bat
app/build.gradle.kts, app/proguard-rules.pro
app/src/main/AndroidManifest.xml
app/src/main/java/com/example/lull/
  LullApp.kt, MainActivity.kt
  data/RuleEntity.kt, RuleDao.kt, AppDatabase.kt, RuleRepository.kt
  domain/SchedulingLogic.kt
  ringer/RingerModeController.kt
  schedule/AlarmScheduler.kt, AlarmReceiver.kt, BootReceiver.kt, ScheduleCoordinator.kt
  ui/RulesViewModel.kt, ui/Format.kt, ui/navigation/AppNavHost.kt,
  ui/screens/RuleListScreen.kt, ui/screens/RuleEditScreen.kt,
  ui/components/TimePickerDialog.kt, ui/theme/Theme.kt
app/src/main/res/values/{strings,colors,themes}.xml, values-ru/strings.xml, values-night/themes.xml
app/src/main/res/drawable/ic_launcher_foreground.xml
app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml, ic_launcher_round.xml
app/src/main/res/xml/backup_rules.xml, data_extraction_rules.xml
```

## 10. Этапы

- **M0. Окружение** — проверить JDK 17, Android SDK (API 36), сеть для wrapper; создать `local.properties` при необходимости.
- **M1. Скелет** — gradle-файлы, wrapper, манифест, тема, ресурсы, пустые Application/Activity. Сборка проходит.
- **M2. Данные** — Room: entity, DAO, БД, репозиторий.
- **M3. Домен и планирование** — SchedulingLogic, RingerModeController, AlarmScheduler, приёмники, ScheduleCoordinator.
- **M4. UI** — ViewModel, навигация, экраны списка и редактирования, баннеры разрешений.
- **M5. Верификация** — `assembleDebug`, `lintDebug`, обновление README/STATUS, инструкции пользователю.

## 11. Риски

- Первый запуск Gradle скачивает дистрибутив и зависимости — может превысить таймаут команды; повторять запуск или отдать пользователю.
- Wrapper требует сети; фолбэки — локальный `gradle wrapper` или синхронизация Android Studio.
- Версии AGP/Kotlin/Compose подобраны совместимыми; при конфликте — поднимать точечно, фиксируя изменения здесь.
