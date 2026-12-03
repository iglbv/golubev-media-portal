# Голубев Илья Дмитриевич РИМ-160980к
# Итоговый проект "Система управления контентом для мультиформатного медиапортала"

## Требования

- Для запуска в Docker: Docker Desktop или Docker Engine с Docker Compose.
- Для локального запуска: JDK 21, PostgreSQL 16 и Redis 7. Для сборки используется Maven Wrapper (`mvnw`).

## 1. Управление контентом

Код разделён по типам контента:

- **Статьи** — пакет [`article`](src/main/java/com/golubev/media_portal/article/): `Article` — модель, `ArticleRepository` — доступ к данным, `ArticleService` — логика, `ArticleController` — HTTP-обработчики.
- **Видео** — пакет [`video`](src/main/java/com/golubev/media_portal/video/), структура аналогична статьям.
- **Подкасты и эпизоды** — пакет [`podcast`](src/main/java/com/golubev/media_portal/podcast/); в нём находятся модели подкаста и эпизода, а также API и работа с данными.

## 2. Web API

REST-контроллеры находятся в пакетах типов контента. Каждый поддерживает создание, получение списка и отдельного материала, изменение и удаление. Рейтинг просмотров обслуживает [`PopularContentController`](src/main/java/com/golubev/media_portal/popular/PopularContentController.java).

Swagger UI и OpenAPI-спецификация генерируются приложением:

- Swagger UI: `http://localhost:8080/swagger-ui/index.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

## 3. Хранение данных

- **PostgreSQL** хранит статьи, видео, подкасты и эпизоды. Миграция схемы Flyway: [`V1__create_content_tables.sql`](src/main/resources/db/migration/V1__create_content_tables.sql).
- **Redis** используется для кеширования материалов и рейтинга просмотров на Sorted Set. Успешные запросы карточек учитываются по текущему UTC-часу; API рейтинга — `GET /api/popular`. Основная логика находится в [`ViewStatisticsService`](src/main/java/com/golubev/media_portal/popular/ViewStatisticsService.java), настройки Redis — в [`RedisConfiguration`](src/main/java/com/golubev/media_portal/config/RedisConfiguration.java).
- Настройки подключения к PostgreSQL и Redis находятся в [`application.properties`](src/main/resources/application.properties); сервисы PostgreSQL и Redis описаны в [`docker-compose.yml`](docker-compose.yml).

## 4. Тестирование

Тесты находятся в `src/test/java`:

- Модульные: [`ArticleServiceTest`](src/test/java/com/golubev/media_portal/article/ArticleServiceTest.java), [`ViewStatisticsServiceTest`](src/test/java/com/golubev/media_portal/popular/ViewStatisticsServiceTest.java).
- Интеграционные: [`ArticleApiIntegrationTest`](src/test/java/com/golubev/media_portal/article/ArticleApiIntegrationTest.java), [`RandomizedContentApiIntegrationTest`](src/test/java/com/golubev/media_portal/RandomizedContentApiIntegrationTest.java).

Запуск всех тестов из корня проекта:

```powershell
.\mvnw.cmd test
```

## 5. Запуск и документация

### Запуск через Docker Compose

Из корня репозитория запустите приложение, PostgreSQL и Redis одной командой:

```powershell
docker compose up --build
```

Адреса после запуска:

- Приложение: http://localhost:8080
- Swagger UI: http://localhost:8080/swagger-ui/index.html
- OpenAPI JSON: http://localhost:8080/v3/api-docs

Чтобы остановить контейнеры, нажмите `Ctrl+C`, затем выполните:

```powershell
docker compose down
```

### Postman

Импортируйте [`postman_collection.json`](postman_collection.json) в Postman. Коллекция содержит CRUD-запросы для статей, видео и подкастов, а также запрос рейтинга популярных материалов.

### Демонстрационный сценарий

Для загрузки демо-данных выполните команду в отдельном терминале:

```powershell
docker compose exec app java -jar /app/app.jar --spring.main.web-application-type=none --app.demo-data.enabled=true
```

Команда добавит 100 случайных материалов (34 статьи, 33 видео и 33 подкаста с эпизодами). Она не создаёт просмотры: для рейтинга откройте материалы через `GET /api/{articles|videos|podcasts}/{id}`.

1. Запустите проект через Docker Compose и откройте Swagger UI.
2. Через `POST /api/articles` создайте статью, затем получите её через `GET /api/articles` и `GET /api/articles/{id}`.
3. Измените статью запросом `PUT /api/articles/{id}` и удалите запросом `DELETE /api/articles/{id}`.
4. Повторите CRUD-сценарий для видео (`/api/videos`) и подкастов (`/api/podcasts`).
5. Несколько раз вызовите `GET /api/articles/{id}` для существующей статьи, чтобы зарегистрировать просмотры, затем запросите `GET /api/popular?limit=10`.

