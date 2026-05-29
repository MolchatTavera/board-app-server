# board-app-server

Серверная часть курсового проекта «Доска объявлений».

## Запуск

```bash
docker compose up -d
./gradlew run
```

Если Gradle Wrapper отсутствует, импортируй проект в IntelliJ IDEA как Gradle Project или запусти:

```bash
gradle run
```

## Переменные окружения

По умолчанию сервер использует локальную PostgreSQL из `docker-compose.yml`.

```text
DB_URL=jdbc:postgresql://localhost:5432/board_app
DB_USER=board_user
DB_PASSWORD=board_password
JWT_SECRET=super-secret-board-app-key
```

## API

- POST `/auth/register`
- POST `/auth/login`
- GET `/categories`
- GET `/ads`
- GET `/ads/{id}`
- GET `/ads/search?query=&categoryId=`
- POST `/ads` с Bearer-токеном
- PUT `/ads/{id}` с Bearer-токеном
- DELETE `/ads/{id}` с Bearer-токеном
- GET `/profile/me` с Bearer-токеном
- GET `/profile/my-ads` с Bearer-токеном
