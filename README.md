# GazavaBank — AdminService

Сервис администрирования для микросервисной архитектуры GazavaBank (Spring Boot 3.3, Java 17, Spring Kafka, PostgreSQL, Spring Security).

## Запуск локально

1. Поднять PostgreSQL и Kafka (KRaft):
   ```bash
   docker compose up -d
   ```
2. Запустить сервис:
   ```bash
   mvn spring-boot:run
   ```
3. Запустить тесты:
   ```bash
   mvn test
   ```

По умолчанию сервис стартует на порту `8085`. Авторизация — HTTP Basic (`admin` / `admin123`, настраивается через `ADMIN_USERNAME` и `ADMIN_PASSWORD`).

## REST API

- `GET /api/admin/users?status=ACTIVE|BLOCKED` — список пользователей из локального снимка
- `GET /api/admin/users/{id}` — карточка пользователя
- `POST /api/admin/users/{id}/block` — блокировка пользователя (`{"reason": "..."}`)
- `POST /api/admin/users/{id}/unblock` — разблокировка пользователя
- `GET /api/admin/credits?status=PENDING|APPROVED|REJECTED` — список кредитных заявок
- `GET /api/admin/credits/{id}` — заявка по ID
- `POST /api/admin/credits/{id}/decision` — одобрение или отклонение (`{"approved": true, "comment": "..."}`)
- `GET /api/admin/payments?status=FLAGGED|APPROVED|CANCELLED` — подозрительные платежи
- `POST /api/admin/payments/{id}/review` — решение по платежу (`{"approve": true, "comment": "..."}`)
- `GET /api/admin/stacking/plans` — тарифы стейкинга
- `POST /api/admin/stacking/plans` — создание тарифа
- `PUT /api/admin/stacking/plans/{id}` — обновление тарифа
- `PATCH /api/admin/stacking/plans/{id}/status?active=true|false` — включение/выключение тарифа
- `GET /api/admin/audit?service=CreditService` — журнал действий администратора

## Топики Kafka (интеграция с остальными сервисами)

| Сервис | Входящий топик (читает AdminService) | Исходящий топик (пишет AdminService) |
|---|---|---|
| `UserService` | `user.events` | `admin.user.commands` |
| `CreditService` | `credit.events` | `admin.credit.decisions` |
| `PaymentService` | `payment.events` | `admin.payment.commands` |
| `StackingService` | `stacking.events` | `admin.stacking.commands` |
