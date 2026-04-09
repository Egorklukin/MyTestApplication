# Messenger Server - Spring Boot

Сервер для мессенджера с функциями авторизации и чатами на Spring Boot без Lombok.

## Технологии

- Java 17
- Spring Boot 3.2.4
- Spring Security + JWT
- Spring Data JPA
- PostgreSQL

## Структура проекта

```
src/main/java/com/messenger/
├── MessengerApplication.java      # Точка входа
├── config/                        # Конфигурация
│   ├── SecurityConfig.java        # Настройки безопасности
│   └── WebConfig.java             # CORS настройки
├── controller/                    # REST контроллеры
│   ├── AuthController.java        # Авторизация
│   ├── ChatController.java        # Чаты и сообщения
│   └── UserController.java        # Пользователи
├── dto/                           # Data Transfer Objects
├── entity/                        # JPA сущности
├── repository/                    # Репозитории
├── security/                      # Безопасность (JWT)
└── service/                       # Бизнес-логика
```

## Настройка PostgreSQL

1. Создайте базу данных:
```sql
CREATE DATABASE messenger_db;
```

2. Обновите настройки в `application.properties`:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/messenger_db
spring.datasource.username=postgres
spring.datasource.password=your_password
```

## Запуск

```bash
./gradlew bootRun
```

Или соберите jar и запустите:
```bash
./gradlew build
java -jar build/libs/messenger-server-0.0.1-SNAPSHOT.jar
```

## API Endpoints

### Авторизация

#### Регистрация
```http
POST /api/auth/register
Content-Type: application/json

{
    "username": "john",
    "email": "john@example.com",
    "password": "password123"
}
```

Ответ:
```json
{
    "token": "eyJhbGciOiJIUzI1NiJ9...",
    "username": "john",
    "userId": 1
}
```

#### Логин
```http
POST /api/auth/login
Content-Type: application/json

{
    "username": "john",
    "password": "password123"
}
```

### Пользователи

#### Получить текущего пользователя
```http
GET /api/users/me
Authorization: Bearer <token>
```

#### Получить всех пользователей
```http
GET /api/users
Authorization: Bearer <token>
```

#### Получить пользователя по ID
```http
GET /api/users/{id}
Authorization: Bearer <token>
```

### Чаты

#### Создать чат
```http
POST /api/chats
Authorization: Bearer <token>
Content-Type: application/json

{
    "name": "Общий чат",
    "userIds": [2, 3]
}
```

#### Получить мои чаты
```http
GET /api/chats
Authorization: Bearer <token>
```

#### Получить чат по ID
```http
GET /api/chats/{chatId}
Authorization: Bearer <token>
```

#### Получить сообщения чата
```http
GET /api/chats/{chatId}/messages
Authorization: Bearer <token>
```

#### Отправить сообщение
```http
POST /api/chats/{chatId}/messages
Authorization: Bearer <token>
Content-Type: application/json

{
    "content": "Привет всем!",
    "chatId": 1
}
```

## Пример использования

1. Зарегистрируйте пользователя:
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"user1","email":"user1@test.com","password":"pass123"}'
```

2. Войдите:
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"user1","password":"pass123"}'
```

3. Используйте токен для доступа к защищенным endpoint'ам:
```bash
curl -X GET http://localhost:8080/api/users/me \
  -H "Authorization: Bearer <ваш_токен>"
```
