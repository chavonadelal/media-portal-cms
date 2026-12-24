# Медиапортал

REST API на Java 21, Spring Boot и Spring Web.

## Функции

Для статей, видео и подкастов доступны создание (`POST`), список и чтение по ID (`GET`), обновление (`PUT`) и удаление (`DELETE`).

| Материал | Путь | Поля |
|---|---|---|
| Статья | `/api/articles` | Заголовок, текст, автор, дата публикации |
| Видео | `/api/videos` | Заголовок, URL, длительность в секундах |
| Подкаст | `/api/podcasts` | Заголовок, список эпизодов |
| Эпизод | В составе подкаста | Номер, заголовок, URL аудиофайла, длительность в секундах |

- **Эпизоды** — добавление, изменение и удаление через полный список в `PUT /api/podcasts/{id}`. Номера уникальны внутри подкаста.
- **API** — входные и выходные DTO в JSON, проверка обязательных полей и форматов, единый формат ошибок (`400` — неверные данные, `404` — материал не найден).
- **Хранение** — PostgreSQL через Spring Data JPA и Hibernate. Flyway автоматически создаёт схему в пустой базе и применяет изменения.
- **Рейтинг** — каждый успешный `GET` по ID засчитывает просмотр. `GET /api/popular` возвращает топ-10 за последние 60 минут (Redis Sorted Sets).
- **Кеш Redis** — чтение по ID кешируется на 10 минут (`@Cacheable`). Обновление и удаление сбрасывают кеш материала (`@CacheEvict`).

## Запуск

Нужны Docker, Docker Compose с поддержкой `--wait` и свободный порт `8080`. Запускайте из корня проекта.

```sh
docker compose up --build --wait
```

[http://localhost:8080/api/articles](http://localhost:8080/api/articles) · [Swagger UI](http://localhost:8080/swagger-ui/index.html) · [OpenAPI](docs/openapi.yaml)

Для остановки выполните `docker compose down`. Данные PostgreSQL сохранятся.

## Демонстрация и тесты

Импортируйте [коллекцию Postman](postman/MediaPortal.postman_collection.json) и нажмите **Run collection**. Она создаст, прочитает и обновит материалы, проверит рейтинг и ошибки `400`, затем удалит записи и проверит `404`.

**Модульные тесты сервисов и интеграционные тесты API** (JUnit 5, Spring Boot Test)

```sh
docker compose -f compose.test.yaml up --build --abort-on-container-exit --exit-code-from tests
```
