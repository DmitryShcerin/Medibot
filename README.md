# 💊 MediBot

Учёт приёма лекарств с напоминаниями. Веб-приложение на Spring Boot с PWA-поддержкой для мобильных устройств.

## Возможности

- 📋 Добавление курсов препаратов (название, дозировка, время приёма, длительность)
- 🔔 Напоминания о приёме через SSE и Push-уведомления
- 🔄 Автоматическое создание повторных курсов
- 📱 PWA — можно установить на телефон как приложение
- 🌙 Тёмная тема
- 🌐 Доступ через интернет (ngrok / localhost.run)
- 🗄️ REST API с JWT-аутентификацией для мобильных клиентов

## Стек

- Java 17+, Spring Boot 3.2.5
- Spring Data JPA, H2 (файловая БД), PostgreSQL (для продакшна)
- Spring Security, JWT (jjwt 0.12.5)
- Thymeleaf + Thymeleaf Layout Dialect
- PWA (Service Worker + Push API)

## Запуск

```bash
# Сборка
mvn clean package -DskipTests

# Запуск
java -jar target/medibot-1.0.0-exec.jar
```

Приложение доступно по адресу `http://localhost:8080`.

## Доступ извне

```bash
# Через localhost.run (без регистрации)
ssh -R 80:localhost:8080 nokey@localhost.run

# Через ngrok
ngrok http 8080
```

## API

| Метод | Путь | Описание |
|-------|------|----------|
| POST | `/api/auth/register` | Регистрация |
| POST | `/api/auth/login` | Вход, получение JWT |
| GET | `/api/medications` | Список препаратов |
| POST | `/api/courses/active` | Активные курсы |

Все API-запросы (кроме auth) требуют заголовок `Authorization: Bearer <token>`.
