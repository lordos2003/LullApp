# Статус проекта Lull («Затишье»)

Обновлять после каждой рабочей сессии (правило — в `AGENTS.md`).

Последнее обновление: 2026-12-17

## Текущее состояние

**MVP завершён**: этапы M0–M5 выполнены, `assembleDebug` / `assembleRelease` / `lintDebug` зелёные. Release APK — 1.2 МБ. Остались ручные шаги: проверка бренда и тест на устройстве.

## Сделано

- [x] 2026-12-17 — согласован план реализации (архитектура, версии, модель данных, UI).
- [x] 2026-12-17 — создана документация: `README.md`, `docs/PLAN.md`, `docs/STATUS.md`, `AGENTS.md`.
- [x] 2026-12-17 — добавлено обязательное правило гигиены проекта в `AGENTS.md`: удалять мусор, неиспользуемые файлы, тесты и скрипты при каждой сессии.
- [x] 2026-12-17 — утверждено название: «Затишье» / **Lull** (международный вариант — перевод, не транслитерация). Документация синхронизирована: README, PLAN, AGENTS. Техническое имя проекта — Lull, пакет-заглушка `com.example.lull`.
- [x] 2026-12-17 — M0: окружение проверено — JDK 17, Android SDK, Android Studio и Gradle **отсутствуют**; сеть для wrapper не проверялась. Для сборки нужна установка JDK 17 + SDK (или Android Studio).
- [x] 2026-12-17 — инициализирован git, подключён удалённый репозиторий `https://github.com/lordos2003/LullApp` (ветка `main`), первый пуш. Зафиксировано правило: **GitHub — источник истины**, каждую сессию заканчивать коммитом и пушем (`AGENTS.md`).
- [x] 2026-12-17 — окружение установлено: JDK 17 (Corretto) → `C:\Android\jdk-17`; Android SDK (platforms;android-36, build-tools;35.0.0, platform-tools, cmdline-tools, лицензии) → `C:\Android\Sdk`; Gradle 8.11.1 → `C:\Android\gradle-8.11.1`; `local.properties` создан. Сеть душит одиночные соединения (~60–200 КБ/с на dl.google.com и services.gradle.org) — дистрибутивы скачаны параллельными диапазонными запросами (10 соединений).
- [x] 2026-12-17 — M1: скелет проекта — Gradle-файлы, version catalog, wrapper, манифест, ресурсы (строки EN/RU, темы, adaptive-иконка `vibration`), `LullApp`, `MainActivity` (плейсхолдер), тема Compose. `assembleDebug` — BUILD SUCCESSFUL (APK собран); `lintDebug` — SUCCESSFUL, ошибок нет, предупреждения некритичные (устаревшие версии зависимостей — так задумано планом; UnusedResources `app_slogan` — пригодится в UI; ObsoleteSdkInt — корректен при minSdk 26).
- [x] 2026-12-17 — M2: слой данных — доменная `ScheduleRule` + `RuleEntity` (мапперы `toDomain`/`fromDomain`), `RuleDao` (observeAll, getEnabledOnce, getById, upsert, delete), `AppDatabase` (имя `lull`, v1, exportSchema=false), `RuleRepository`, `AppContainer` в `LullApp` (ручной DI). В сборку добавлены KSP 2.1.0-1.0.29 и Room 2.6.1 (совместимы с Kotlin 2.1.0). `assembleDebug` — BUILD SUCCESSFUL.
- [x] 2026-12-17 — M3: домен и планирование — `SchedulingLogic` (`RuleWindow`, окна через полночь, `isCovered` по якорям сегодня/вчера, `nextBoundary` по якорям -1..8, `desiredMode`, `RingerMode`), `RingerModeController` (`ApplyResult`), `AlarmScheduler` (exact → fallback `setWindow` 10 мин, request code 1001), `AlarmReceiver`/`BootReceiver` (`goAsync()`, `exported="false"`, фильтры BOOT/TIME/TIMEZONE/MY_PACKAGE_REPLACED), `ScheduleCoordinator` (`resync`/`handleAlarm`), приёмники в манифесте. Поправка к плану: якорь -1 в `nextBoundary` — конец активного ночного окна, начавшегося вчера (PLAN §5 синхронизирован).
- [x] 2026-12-17 — малый размер APK (требование пользователя): `material-icons-extended` исключён (PLAN §3), релиз с R8 `minify + shrinkResources` (PLAN §2). `assembleRelease` — SUCCESSFUL, release APK 677 КБ.
- [x] 2026-12-17 — M4: UI — NavHost `list` / `edit/{ruleId}`; список: TopAppBar, FAB, баннеры разрешений (DND и точные будильники на API 31+, обновляются на ON_RESUME), карточки правил (имя, дни, «22:00 – 07:00», Switch, Delete, тап → редактирование), карточка-пояснение про объединение пересечений; редактирование: имя, `FlowRow` из FilterChip (имена дней — из `java.time`, локале-зависимые), Material3 `TimePicker` в `AlertDialog` (24 ч), Switch, валидация (дни не пустые, start ≠ end), подтверждение удаления, сохранение — Check в TopAppBar. `RulesViewModel`: `observeAll` → StateFlow, `resync(false)` при инициализации, после save/delete/toggle — `handleAlarm()` (PLAN §6 синхронизирован). Строки EN/RU синхронны. Новые зависимости: navigation-compose, lifecycle-viewmodel-compose, lifecycle-runtime-compose. `assembleDebug` + `lintDebug` — SUCCESSFUL.
- [x] 2026-12-17 — M5: финальная верификация — `assembleDebug` + `assembleRelease` + `lintDebug` одним прогоном: BUILD SUCCESSFUL. Release APK 1.23 МБ (R8 + shrinkResources), debug APK 10 МБ (норма). Устройств не подключено — установка и живой тест за пользователем. README синхронизирован (структура фактическая).
- [x] 2026-12-17 — баг ручного теста: приложение не отображалось в системном списке «Доступ к режиму „Не беспокоить“» и DND-доступ нельзя было выдать — в манифесте не хватало `ACCESS_NOTIFICATION_POLICY`. Разрешение добавлено в манифест (PLAN §8 синхронизирован), `assembleDebug` пересобран, APK готов к повторной установке.
- [x] 2026-12-17 — исправление по итогам ручного теста №2: в окне вибрации звонок шёл без звука и без вибрации (значок вибро в трее был) — «Вибрация при звонке» (`VIBRATE_WHEN_RINGING`) — отдельная системная настройка, которую `setRingerMode()` не меняет. Теперь при VIBRATE приложение выставляет `VIBRATE_WHEN_RINGING=1` (прежнее значение сохраняется в SharedPreferences и восстанавливается при NORMAL); добавлены `WRITE_SETTINGS` в манифест и баннер «Изменение системных настроек» в списке; PLAN §2/§7/§8 синхронизированы. `assembleDebug` + `lintDebug` зелёные.
- [x] 2026-12-17 — тест «Вибрация при звонке» всё ещё без вибрации. Вероятная причина: разрешение «Изменение системных настроек» выдано позже, чем применился режим (запись `VIBRATE_WHEN_RINGING` идёт только при `apply()`, повторно — на следующей границе). Добавлено: `reapplyIfCovered()` — повторное применение расписания при изменении статуса разрешений на ON_RESUME; логи тега `Lull` в `RingerModeController` (для `adb logcat`); версия 1.1 (versionCode 2). Сборка зелёная; ждём диагностику с устройства.

## Следующие шаги

- [ ] Ручной тест на устройстве: установить `app/build/outputs/apk/debug/app-debug.apk`, выдать DND-доступ и точные будильники через баннеры, проверить переключения по расписанию (ночное окно через полночь, пересечение правил, перезагрузка телефона).
- [ ] Бренд: вручную проверить занятость — домены `lull.app`, `lull.io`, `getlull.app`, `lullapp.com`; соцсети `@lull.app`, `@getlull`; имя "Lull" в Google Play/RuStore; товарный знак (классы 9/42 — WIPO Global Brand DB / Роспатент; учесть дистанцию до матрасного бренда Lull).

## Блокеры

- Нет. Окружение готово; на этой машине сборку запускать как `JAVA_HOME=C:\Android\jdk-17` + локальный Gradle `C:\Android\gradle-8.11.1\bin\gradle.bat` (wrapper при первом запуске будет ~40 минут качать дистрибутив из-за троттлинга сети).

## Решения, зафиксированные ранее

- Пересечение правил = объединение окон; один будильник на ближайшую границу; ручные изменения звука перезаписываются на следующей границе. Полный список — `docs/PLAN.md` §2.
