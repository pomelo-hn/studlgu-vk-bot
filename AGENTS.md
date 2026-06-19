# Инструкции для работы с репозиторием

## Проект

`vk-bot` - Java/Spring Boot приложение для VK Callback API. Бот принимает события VK через единый HTTP endpoint, обрабатывает команды пользователя, меню, календарь событий, обращения, мотивационные сообщения и загрузку фотографий меню.

## Стек

- Java 21
- Spring Boot 4.0.3
- Gradle Wrapper
- VK Java SDK `com.vk.api:sdk:1.0.16`
- Lombok
- Jackson, включая `jackson-datatype-jsr310`
- JUnit Platform и Spring Boot test starter

## Основные команды

Для Windows/PowerShell:

```powershell
.\gradlew.bat build
.\gradlew.bat test
.\gradlew.bat bootRun
```

Для Unix-like окружения:

```bash
./gradlew build
./gradlew test
./gradlew bootRun
```

Запуск одного тестового класса:

```powershell
.\gradlew.bat test --tests "com.studlgu.vkbot.VkBotApplicationTests"
```

Для тестов, которым нужен Spring context, задавайте обязательные переменные окружения. В локальных проверках удобно использовать отдельные файлы в `build/`, чтобы не менять рабочие данные:

```powershell
$env:VKBOT_GROUP_ID='236159015'
$env:VKBOT_CONFIRMATION_CODE='test-confirmation-code'
$env:VKBOT_ACCESS_TOKEN='test-access-token'
$env:VKBOT_WEEK_START_DATE='2025-09-01'
$env:VKBOT_EDITOR_ROLES='administrator;moderator;editor;creator'
$env:VKBOT_PHOTO_STORAGE_PATH='./build/test-menu-photos'
$env:VKBOT_EVENTS_STORAGE_PATH='./build/test-events.json'
$env:VKBOT_APPEALS_STORAGE_PATH='./build/test-appeals.json'
$env:VKBOT_MOTIVATIONS_STORAGE_PATH='./build/test-motivations.json'
.\gradlew.bat test
```

## Архитектура

Основной поток обработки:

```text
CallbackController -> CallbackService -> ICallbackHandler -> CommandHandlerService -> CommandHandler
```

- `CallbackController` принимает `POST /callback`, десериализует `CallbackRequest` и, если в сообщении есть payload, мапит его в `Payload`.
- `CallbackService` определяет тип callback-события, учитывает состояние пользователя из `UserStateCache` и выбирает Spring bean обработчика через `CallbackType`.
- `ICallbackHandler` обрабатывает конкретный callback-тип VK.
- `MessageNewHandler` и другие callback handlers передают команды в `CommandHandlerService`, когда событие является пользовательской командой.
- `CommandHandlerService` маршрутизирует `CommandType` к реализации `CommandHandler`.
- Команды описаны через `CommandType`; каждый обработчик возвращает свой тип через `getType()`.

Состояния многошаговых сценариев хранятся в `UserStateCache` и перечислены в `UserState`. Через них реализованы загрузка фото, добавление мотиваций, создание/удаление событий и работа с обращениями.

## Важные директории и файлы

- `src/main/java/com/studlgu/vkbot/controller` - HTTP controller и callback logging filter.
- `src/main/java/com/studlgu/vkbot/config` - Spring configuration для VK SDK.
- `src/main/java/com/studlgu/vkbot/model` - DTO callback-запросов, payload, событий и обращений.
- `src/main/java/com/studlgu/vkbot/service/handler/callback` - обработка callback-событий VK и выбор callback handler.
- `src/main/java/com/studlgu/vkbot/service/handler/callback/impl` - реализации callback handlers.
- `src/main/java/com/studlgu/vkbot/service/handler/command` - интерфейс, enum и маршрутизация команд бота.
- `src/main/java/com/studlgu/vkbot/service/handler/command/impl` - реализации команд.
- `src/main/java/com/studlgu/vkbot/service/handler/utils` - вспомогательные сервисы: клавиатуры, роли, состояние пользователя, фото, события, обращения, мотивации, календарные изображения и VK upload.
- `src/main/resources/application.properties` - конфигурация приложения.
- `src/test/java/com/studlgu/vkbot` - unit/integration tests.
- `docs/superpowers/specs` и `docs/superpowers/plans` - проектные спецификации и планы, если задача велась через Superpowers workflow.
- `events.json` - файловое хранилище событий по умолчанию.
- `menu_photos` - локальное хранилище фотографий меню по умолчанию.

## Конфигурация

Ключевые свойства из `application.properties`:

```properties
vkbot.group-id=${VKBOT_GROUP_ID}
vkbot.confirmation-code=${VKBOT_CONFIRMATION_CODE}
vkbot.access-token=${VKBOT_ACCESS_TOKEN}
vkbot.week-start-date=${VKBOT_WEEK_START_DATE}
vkbot.editor-roles=${VKBOT_EDITOR_ROLES}
vkbot.photo.storage.path=${VKBOT_PHOTO_STORAGE_PATH:./menu_photos}
vkbot.events.storage.path=${VKBOT_EVENTS_STORAGE_PATH:./events.json}
vkbot.appeals.storage.path=${VKBOT_APPEALS_STORAGE_PATH:./appeals.json}
vkbot.motivations.storage.path=${VKBOT_MOTIVATIONS_STORAGE_PATH:./motivations.json}
```

Токены и секреты не хранить в репозитории. Для локального запуска использовать переменные окружения, параметры запуска или ignored-файлы.

## Практические правила

- Сохранять существующий стиль Spring services/handlers и не вводить новые архитектурные слои без необходимости.
- Для новой команды добавлять значение в `CommandType`, реализацию `CommandHandler` и, если нужно, кнопку в `StandardKeyboard`.
- Для нового callback-типа добавлять значение в `CallbackType` и реализацию `ICallbackHandler`; имя bean должно совпадать с `handlerName` в `CallbackType`.
- Для многошаговых пользовательских сценариев использовать `UserState`, `UserStateCache` и отдельный input callback handler, как в сценариях `ADD_EVENT_INPUT`, `DELETE_EVENT_INPUT`, `MOTIVATION_INPUT` и `APPEAL_INPUT`.
- Для кнопок VK использовать payload с полем `command`; при добавлении параметров payload проверять соответствующий DTO `Payload`.
- Файловые хранилища (`EventRepository`, `AppealRepository`, `MotivationRepository`, `PhotoStorage`) защищены lock-ами; при изменении их поведения сохранять потокобезопасность и не писать тесты в рабочие `events.json`, `appeals.json`, `motivations.json` или `menu_photos`.
- После изменений в бизнес-логике запускать `.\gradlew.bat test`.
- Документальные изменения обычно не требуют тестового прогона, если код и конфигурация не менялись.
- Не трогать пользовательские изменения в рабочем дереве, если они не относятся к текущей задаче.
- Не коммитить build artifacts, `.gradle`, `.idea`, `.vscode`, локальные IDE-файлы и временные JSON/фото-хранилища.
- Сохранять русскоязычные документы и строки в UTF-8. В репозитории уже есть участки с некорректно отображающейся кириллицей; не расширять проблему и не править такие строки в рамках несвязанных задач.

## Текущее базовое состояние

На момент подготовки этого файла проект уже содержит тесты для callback routing, команд, клавиатур, событий, обращений и мотиваций. Перед началом новой задачи проверяйте актуальное состояние командой `git -c safe.directory=D:/java/vk-bot status --short`; в этой среде обычный `git status` может требовать `safe.directory` из-за владельца рабочей директории.
