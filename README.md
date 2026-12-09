# MCP-сервер для Google Classroom на Java

Якименко Олександр, група ТЦР-31.

## Проблема
У студента багато курсів у Google Classroom. Щоб зрозуміти, що ще не здано і коли дедлайни, треба відкривати кожен курс окремо. AI-асистенти (Claude Code, Claude Desktop, Cursor) напряму до Classroom не мають доступу.

## Рішення
MCP (Model Context Protocol) — відкритий протокол, через який AI-асистент викликає зовнішні інструменти. Цей проєкт — MCP-сервер на Spring Boot, який через Google Classroom API читає курси, завдання, статуси здачі й оголошення. Асистент викликає його інструменти й відповідає на питання на кшталт «що мені здати цього тижня?».

Сервер **лише читає** дані: усі доступи OAuth у режимі `readonly`, нічого не здається і не змінюється.

## Інструменти
| Інструмент | Параметри | Що повертає |
|---|---|---|
| `list_courses` | — | активні курси: id, назва, секція, посилання |
| `list_coursework` | `courseId` | завдання курсу: дедлайн, макс. бал, статус здачі, оцінка |
| `upcoming_deadlines` | `days` (за замовч. 7) | нездані завдання з усіх курсів з дедлайном у найближчі N днів |
| `list_announcements` | `courseId` | останні 10 оголошень курсу |

Дати повертаються за київським часом.

## Технології
- Java 21, Maven
- Spring Boot 4.2, Spring AI MCP Server 2.1 (транспорт stdio)
- Google Classroom API, Google OAuth Client

## Структура
```
src/main/java/ua/duikt/classroom/
├── ClassroomMcpApplication.java   запуск сервера або входу в Google (--auth)
├── GoogleConfig.java              OAuth 2.0 і клієнт Classroom
├── ClassroomService.java          запити до Classroom API
├── ClassroomTools.java            MCP-інструменти (@McpTool)
└── dto/                           CourseInfo, TaskInfo, AnnouncementInfo
```

## Налаштування

### 1. OAuth-клієнт Google (один раз)
1. <https://console.cloud.google.com/> → створити проєкт.
2. **APIs & Services → Library** → **Google Classroom API** → **Enable**.
3. **Google Auth Platform** → **Get started**: Audience — **External**, у **Test users** додати свою пошту.
4. **Clients → Create client** → **Desktop app** → **Download JSON**.
5. Зберегти файл як `credentials.json` у корені проєкту.

### 2. Збірка
```
mvn package
```
Результат — `target/classroom-mcp-java.jar`.

### 3. Вхід у Google (один раз)
```
java -jar target/classroom-mcp-java.jar --auth
```
Відкриється браузер: увійти акаунтом Classroom і дозволити доступ. Токен збережеться в папку `tokens/`.

### 4. Підключення до Claude Code
```
claude mcp add classroom-java -s user -- java -jar D:\шлях\classroom-mcp-java\target\classroom-mcp-java.jar --google.dir=D:\шлях\classroom-mcp-java
```
`--google.dir` — папка, де лежать `credentials.json` і `tokens/`. Перевірка: `claude mcp list` → `classroom-java ✔ Connected`.

## Приклади запитів до асистента
- «Які в мене курси?»
- «Що не здано з Java?»
- «Які дедлайни на найближчі два тижні?»
- «Що нового в оголошеннях курсу з мобільної розробки?»

## Особливості реалізації
- Протокол MCP передає JSON через stdout, тому банер Spring і вивід логів у консоль вимкнені, логи пишуться у `logs/classroom-mcp.log`.
- Classroom зберігає дедлайн у UTC, сервер переводить його в київський час.
- Якщо один курс не відповідає (помилка Google API), `upcoming_deadlines` пропускає його і показує решту.
- `credentials.json` і `tokens/` — секрети, вони додані в `.gitignore`.
