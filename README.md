# RKSP Кулагин Яков

### Сервис №1: ingest-service
Сервис приема данных о событиях.

**Сценарий:**
1. Получает POST запрос на `/api/v1/events`
2. Отправляет полученные данные в RabbitMQ в очередь `events.raw`

**Особенности:**
- Swagger API документация
- Взаимодействие с RabbitMQ

### Сервис №2: processor-service
Сервис обработки и агрегации данных.

**Сценарий 1 (Асинхронная обработка):**
1. Слушает очередь `events.raw` из RabbitMQ
2. Записывает события в таблицу PostgreSQL `сырые_события_студентов`

**Сценарий 2 (Синхронная агрегация):**
1. Получает POST запрос на `/api/v1/events/count`
2. Получает количество записей из таблицы PostgreSQL
3. Записывает статистику в таблицу ClickHouse `агреганы_событий_студентов`

**Особенности:**
- Swagger API документация
- Взаимодействие с RabbitMQ, PostgreSQL и ClickHouse
- Docker Compose конфигурация для инфраструктуры

### Базы данных

**RabbitMQ:**
- Очередь: `events.raw`

**PostgreSQL:**
- Таблица: `сырые_события_студентов`
  - идентификатор
  - фамилия
  - имя
  - группа
  - дата_события
  - время_получения

**ClickHouse:**
- Таблица: `агреганы_событий_студентов`
  - дата_и_время_записи
  - количество_записей

## Требования

### Минимальные требования
- **Java 17+** (протестировано на Java 25.0.1)
- **Maven 3.6+** (рекомендуется 3.9+)
- **Docker & Docker Compose** (для запуска инфраструктуры)

### Компоненты инфраструктуры (Docker)
- **PostgreSQL 15** (порт 5432)
- **ClickHouse 21.0+** (порты 8123, 9000)
- **RabbitMQ 3.8+** (порты 5672, 15672)

### Рекомендуемая конфигурация
- ОС: Windows 10/11, macOS 10.15+, Linux (Ubuntu 20.04+)
- ОЗУ: минимум 4 ГБ (рекомендуется 8 ГБ)
- Свободное место на диске: минимум 2 ГБ
- Пропускная способность интернета: для скачивания Maven зависимостей

## Установка и запуск

### 📌 Быстрый запуск (рекомендуется)

Используйте подготовленные batch-файлы:

**Терминал 1 - Запуск инфраструктуры:**
```bash
cd processor-service
docker-compose up -d
```

**Терминал 2 - Запуск ingest-service:**
```bash
run_ingest.bat
```
Или вручную:
```bash
cd ingest-service
mvn spring-boot:run
```

**Терминал 3 - Запуск processor-service:**
```bash
run_processor.bat
```
Или вручную:
```bash
cd processor-service
mvn spring-boot:run
```

### Шаг за шагом

#### Шаг 1: Запуск инфраструктуры

Перейдите в директорию `processor-service` и запустите Docker Compose:

```bash
cd processor-service
docker-compose up -d
```

Это запустит контейнеры:
- **PostgreSQL** (порт 5432) - для хранения событий
- **ClickHouse** (порт 8123, 9000) - для аналитики
- **RabbitMQ** (порт 5672, управление на 15672) - для обмена сообщениями

**Проверка статуса контейнеров:**
```bash
docker ps --format "table {{.Names}}\t{{.Status}}"
```

Все контейнеры должны иметь статус `Up` (здоровые).

Скрипты инициализации автоматически создадут необходимые таблицы:
- `sql/postgres_init.sql` - для PostgreSQL таблица `сырые_события_студентов`
- `sql/clickhouse_init.sql` - для ClickHouse таблица `агреганы_событий_студентов`

#### Шаг 2: Сборка проекта

Из корневой директории проекта:

```bash
mvn clean install
```

**Результат:** Оба JAR-файла будут созданы:
- `ingest-service/target/ingest-service-0.0.1-SNAPSHOT.jar`
- `processor-service/target/processor-service-0.0.1-SNAPSHOT.jar`

#### Шаг 3: Запуск ingest-service

**Вариант 1 - Через Maven (рекомендуется для разработки):**
```bash
cd ingest-service
mvn spring-boot:run
```

**Вариант 2 - Через JAR файл (для продакшена):**
```bash
cd ingest-service
java -jar target/ingest-service-0.0.1-SNAPSHOT.jar
```

✅ Сервис будет доступен на `http://localhost:8080`

✅ Swagger документация: `http://localhost:8080/swagger-ui.html`

#### Шаг 4: Запуск processor-service

**В отдельном терминале:**

**Вариант 1 - Через Maven (рекомендуется для разработки):**
```bash
cd processor-service
mvn spring-boot:run
```

**Вариант 2 - Через JAR файл (для продакшена):**
```bash
cd processor-service
java -jar target/processor-service-0.0.1-SNAPSHOT.jar
```

✅ Сервис будет доступен на `http://localhost:8081`

✅ Swagger документация: `http://localhost:8081/swagger-ui.html`

### Автоматическое тестирование

Используйте подготовленный скрипт для проверки всех API:

```bash
test_services.bat
```

Этот скрипт проверит:
- Доступность Swagger UI обоих сервисов
- Возможность отправки события через ingest-service
- Возможность получения статистики через processor-service

## Использование API

### 1. Отправка события через ingest-service

```bash
curl -X POST http://localhost:8080/api/v1/events \
  -H "Content-Type: application/json" \
  -d '{
    "идентификатор": 1,
    "фамилия": "Иванов",
    "имя": "Иван",
    "группа": "ПМ-22",
    "дата_события": "2026-02-24",
    "время_получения": "2026-02-24T10:30:00"
  }'
```

Событие будет добавлено в очередь RabbitMQ `events.raw` и автоматически обработано processor-service.

### 2. Получение статистики через processor-service

```bash
curl -X POST http://localhost:8081/api/v1/events/count
```

Это запустит:
- Подсчет всех записей в таблице PostgreSQL
- Запись статистики в ClickHouse с текущей датой и временем

## Доступ к сервисам

| Сервис | URL | Порт | Статус |
|--------|-----|------|--------|
| **ingest-service** | http://localhost:8080 | 8080 | ✅ Принимает события |
| **ingest-service Swagger** | http://localhost:8080/swagger-ui.html | 8080 | 📖 API документация |
| **processor-service** | http://localhost:8081 | 8081 | ✅ Обрабатывает события |
| **processor-service Swagger** | http://localhost:8081/swagger-ui.html | 8081 | 📖 API документация |
| **RabbitMQ Management** | http://localhost:15672 | 15672 | 📊 Мониторинг очередей |
| **PostgreSQL** | localhost:5432 | 5432 | 💾 База данных |
| **ClickHouse** | http://localhost:8123 | 8123 | 📈 Аналитическая БД |

### Учетные данные

**RabbitMQ Management Console:**
- Пользователь: `guest`
- Пароль: `guest`

**PostgreSQL:**
- Host: `localhost`
- Port: `5432`
- Username: `postgres`
- Password: `postgres`
- Database: `postgres`

**ClickHouse:**
- Host: `localhost`
- HTTP Port: `8123`
- Native Protocol Port: `9000`
- Username: `default`
- Password: (пусто)

## Конфигурация

Основные файлы конфигурации:

- `ingest-service/src/main/resources/application.yml` - конфигурация ingest-service
- `processor-service/src/main/resources/application.yml` - конфигурация processor-service
- `processor-service/docker-compose.yml` - конфигурация инфраструктуры
- `processor-service/clickhouse-users.xml` - конфигурация пользователей ClickHouse

## Остановка системы

```bash
# Остановить приложения Spring Boot (Ctrl+C в соответствующих терминалах)

# Остановить и удалить контейнеры Docker
cd processor-service
docker-compose down
```

## Структура проекта

```
RKSP_Kulagin_Iakov/
├── pom.xml (parent POM)
├── README.md (этот файл)
├── run_ingest.bat (быстрый запуск ingest-service)
├── run_processor.bat (быстрый запуск processor-service)
├── test_services.bat (тестирование API)
├── TESTING_RESULTS.md (подробный отчет о тестировании)
├── TEST_SUMMARY.md (краткий итоговый отчет)
├── ingest-service/
│   ├── pom.xml
│   ├── target/
│   │   └── ingest-service-0.0.1-SNAPSHOT.jar
│   └── src/main/
│       ├── java/ru/rksp/kulagin/
│       │   ├── KulaginApplication.java
│       │   ├── config/
│       │   │   ├── JacksonConfig.java
│       │   │   └── RabbitMQConfig.java
│       │   ├── controller/EventController.java
│       │   └── dto/EventDto.java
│       └── resources/application.yml
├── processor-service/
│   ├── pom.xml
│   ├── docker-compose.yml
│   ├── clickhouse-users.xml
│   ├── target/
│   │   └── processor-service-0.0.1-SNAPSHOT.jar
│   ├── sql/
│   │   ├── postgres_init.sql
│   │   └── clickhouse_init.sql
│   └── src/main/
│       ├── java/ru/rksp/kulagin/
│       │   ├── KulaginApplication.java
│       │   ├── config/
│       │   │   ├── DatabaseConfig.java
│       │   │   └── RabbitMQConfig.java
│       │   ├── controller/EventController.java
│       │   ├── dto/EventDto.java
│       │   ├── entity/RawEvent.java
│       │   ├── repository/RawEventRepository.java
│       │   └── service/EventProcessorService.java
│       └── resources/application.yml
└── .git/
```

### Вспомогательные файлы

- **run_ingest.bat** - быстрый запуск ingest-service через Maven
- **run_processor.bat** - быстрый запуск processor-service через Maven
- **test_services.bat** - автоматическое тестирование всех API
- **TESTING_RESULTS.md** - полный отчет о тестировании с версией Java и статусом всех компонентов
- **TEST_SUMMARY.md** - краткий итоговый отчет с исправленными проблемами

## Troubleshooting

### ⚠️ Docker контейнеры не запускаются

**Решение:**
1. Проверьте, что Docker Desktop запущен
2. Проверьте доступность портов: 5432, 5672, 8123, 9000
3. Посмотрите логи контейнеров:
```bash
docker-compose logs
```

### ⚠️ Порты 8080 или 8081 уже заняты

**Решение:**
1. Найдите процесс на портах:
```bash
netstat -ano | findstr :8080
netstat -ano | findstr :8081
```

2. Остановите процесс:
```bash
taskkill /PID <process_id> /F
```

Или запустите сервисы на других портах, изменив `application.yml`:
```yaml
server:
  port: 8090  # вместо 8080
```

### ⚠️ Ошибки подключения к RabbitMQ

**Решение:** Убедитесь, что RabbitMQ контейнер запущен:
```bash
docker ps | findstr rabbitmq
docker-compose logs rabbitmq
```

Параметры подключения в `application.yml`:
```yaml
spring:
  rabbitmq:
    host: localhost
    port: 5672
    username: guest
    password: guest
```

### ⚠️ Ошибки подключения к PostgreSQL

**Решение:** Проверьте соединение:
```bash
docker exec postgres psql -U postgres -c "SELECT version();"
```

Параметры подключения в `processor-service/application.yml`:
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/postgres
    username: postgres
    password: postgres
    driver-class-name: org.postgresql.Driver
```

### ⚠️ Ошибка: "Project duplicated in the reactor"

**Решение:** Убедитесь, что в `processor-service/pom.xml` правильный artifactId:
```xml
<artifactId>processor-service</artifactId>  <!-- НЕ ingest-service -->
```

### ⚠️ Maven не находит зависимости

**Решение:** Обновите локальный репозиторий Maven:
```bash
mvn clean install -U
```

### ⚠️ Сервис запустился, но не обрабатывает события

**Решение:** Проверьте логи сервиса на ошибки подключения к RabbitMQ, PostgreSQL или ClickHouse. Убедитесь, что `application.yml` содержит правильные параметры подключения.

### ⚠️ Таблица в ClickHouse не создается

**Решение:** Создайте таблицу вручную через веб-интерфейс ClickHouse:
1. Откройте http://localhost:8123/play
2. Выполните SQL:
```sql
CREATE TABLE IF NOT EXISTS агреганы_событий_студентов (
    дата_и_время_записи DateTime,
    количество_записей UInt64
) ENGINE = MergeTree()
ORDER BY дата_и_время_записи
```

## Статус тестирования

✅ **Все системы протестированы и функциональны (24.02.2026)**

Детальные отчеты:
- [TESTING_RESULTS.md](TESTING_RESULTS.md) - полный отчет о тестировании
- [TEST_SUMMARY.md](TEST_SUMMARY.md) - краткий итоговый отчет

## Лицензия

MIT
