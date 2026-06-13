# task-ziatdinova-dilyara-itis-parnas-it

Микросервис обработки заказов, разработанный на Java и Spring Boot.

## Архитектура

Проект построен по классической многослойной архитектуре:
* **Контроллеры (REST API):** Обработка входящих HTTP-запросов и валидация (Jakarta Validation).
* **Сервисы (Бизнес-логика):** Управление жизненным циклом заказа, вычисление итоговой суммы и публикация событий в RabbitMQ.
* **Репозитории (Data Access):** Работа с БД через Spring Data JPA. Включает кастомные запросы (JPQL) для подсчета трат клиента.
* **Асинхронное взаимодействие:** При создании заказа отправляется событие в очередь `order.created`. Слушатель (`@RabbitListener`) перехватывает его и меняет статус заказа на `PROCESSING`.

**Ключевые технологии:**
* Java 17, Spring Boot 3.3.0
* PostgreSQL + Liquibase (миграции БД)
* RabbitMQ (Spring AMQP)
* MapStruct (маппинг DTO ↔ Entity)
* Springdoc OpenAPI (Swagger UI)
* Spring Boot Actuator (метрики и мониторинг)
* Глобальная обработка исключений (`@RestControllerAdvice`)

---

## Инструкция по запуску

Для запуска проекта понадобятся **Docker**, **Docker Compose** и **Java 17**.

### В корне проекта выполнить команду для поднятия контейнеров с PostgreSQL и RabbitMQ:
```bash
docker-compose up -d

Контейнеры будут доступны по портам:
PostgreSQL: 5433 (пароль/пользователь: postgres)
RabbitMQ: 5672 (Management UI: http://localhost:15672, guest/guest)

### Документация API (Swagger)
После успешного запуска приложения, документация Swagger UI будет доступна по адресу:
http://localhost:8080/swagger-ui.html

### Доступ к метрикам Actuator:
http://localhost:8080/actuator

### Примеры curl-запросов
1. Создание нового заказа
``bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerName": "Иван Иванов",
    "items": [
      {
        "productName": "Ноутбук",
        "quantity": 1,
        "price": 100000.00
      },
      {
        "productName": "Мышка",
        "quantity": 2,
        "price": 1500.00
      }
    ]
  }'
(Ожидаемый ответ: 201 Created. В фоне брокер изменит статус на PROCESSING)

2. Получение списка заказов (с пагинацией и сортировкой)
``bash
curl -X GET "http://localhost:8080/api/orders?page=0&size=10&sort=orderDate,desc"
3. Получение списка заказов по статусу
``bash
curl -X GET "http://localhost:8080/api/orders?status=PROCESSING&page=0&size=5"
4. Получение заказа по ID
Заменить <order-uuid> на реальный ID заказа (например, 123e4567-e89b-12d3-a456-426614174000):
``bash
curl -X GET http://localhost:8080/api/orders/<order-uuid>
5. Обновление статуса заказа
Доступные статусы: CREATED, PROCESSING, COMPLETED, CANCELED.
``bash
curl -X PUT "http://localhost:8080/api/orders/<order-uuid>/status?status=COMPLETED"
