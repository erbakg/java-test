# Axelor NBKR Currency Rates

Модуль для Axelor ERP, который загружает ежедневные курсы валют с официального XML НБКР:

```text
https://www.nbkr.kg/XML/daily.xml
```

Проект рассчитан на Java 11 и Axelor Open Platform 7.x.

## Быстрый запуск через Docker

Требуется только Docker Compose.

```bash
git clone https://github.com/<owner>/axelor-nbkr-currency-rates.git
cd axelor-nbkr-currency-rates
cp .env.example .env
docker compose up --build
```

Если используется старая команда Compose:

```bash
docker-compose up --build
```

После старта откройте:

```text
http://localhost:8080/axelor-nbkr-currency-rates
```

По умолчанию контейнеры используют:

```text
PostgreSQL database: axelor_nbkr
PostgreSQL user: axelor
PostgreSQL password: axelor
PostgreSQL host port: 5433
Application port: 8080
Timezone: Asia/Bishkek
```

Эти значения можно поменять в `.env`.

## Локальный запуск без Docker

Нужны Java 11, Gradle и PostgreSQL.

Создайте БД:

```bash
createdb axelor_nbkr
psql -d postgres -c "CREATE ROLE axelor LOGIN PASSWORD 'axelor' CREATEDB;"
psql -d postgres -c "ALTER DATABASE axelor_nbkr OWNER TO axelor;"
```

Запуск:

```bash
./scripts/dev/run-local.sh
```

Локальный конфиг лежит в:

```text
config/axelor-local.properties
```

## Ручное обновление курсов

В интерфейсе Axelor откройте:

```text
NBKR Currency Rates -> Currency Rates
```

Нажмите кнопку:

```text
Update from NBKR
```

При повторном запуске за тот же день записи не дублируются. Сервис ищет строку по `date + code` и обновляет `name`, `nominal`, `rate`.

## Ежедневный запуск

Модуль автоматически создает schedule при первой установке:

```text
Name: nbkr.currency.rate.daily
Job: kg.nbkr.axelor.currency.jobs.CurrencyRateDailyJob
Cron: 0 0 9 * * ?
Active: true
```

Cron `0 0 9 * * ?` запускает импорт каждый день в 09:00. В Docker Compose timezone по умолчанию выставлен в `Asia/Bishkek`, поэтому это 09:00 Кыргызстана.

Проверка schedule в Docker-БД:

```bash
docker compose exec db psql -U axelor -d axelor_nbkr \
  -c "select name, active, job, cron from meta_schedule where name = 'nbkr.currency.rate.daily';"
```

Для быстрого теста cron можно временно поставить запуск каждую минуту и перезапустить app:

```bash
docker compose exec db psql -U axelor -d axelor_nbkr \
  -c "update meta_schedule set cron = '0 */1 * * * ?', active = true where name = 'nbkr.currency.rate.daily';"
docker compose restart app
docker compose logs -f app
```

В логах должен появиться текст:

```text
NBKR daily job completed
```

## Что реализовано

- Entity `CurrencyRate`.
- Поля: `code`, `name`, `nominal`, `rate`, `date`.
- Unique constraint: `date + code`.
- HTTP-загрузка XML НБКР через Java 11 `HttpClient`.
- Безопасный XML parser с защитой от XXE.
- Transactional upsert в Axelor repository.
- HTTP-загрузка выполняется вне DB transaction; сохранение выполняется отдельной короткой транзакцией.
- Защита от параллельного запуска cron job и одновременных импортов внутри JVM.
- Ручной запуск через `action-method`.
- Quartz job для автоматического запуска.

NBKR-настройки находятся в `config/axelor-docker.properties` и `config/axelor-local.properties`:

```properties
nbkr.currency.daily-url = https://www.nbkr.kg/XML/daily.xml
nbkr.currency.connect-timeout-seconds = 15
nbkr.currency.request-timeout-seconds = 30
```

Основные файлы:

```text
modules/axelor-currency-rate/src/main/resources/domains/CurrencyRate.xml
modules/axelor-currency-rate/src/main/resources/views/CurrencyRate.xml
modules/axelor-currency-rate/src/main/java/kg/nbkr/axelor/currency/service/CurrencyRateImportServiceImpl.java
modules/axelor-currency-rate/src/main/java/kg/nbkr/axelor/currency/jobs/CurrencyRateDailyJob.java
```

## Проверка парсера

Быстрая проверка без запуска Axelor:

```bash
./scripts/dev/check-parser.sh
```

## GitHub Actions

В репозитории есть workflow:

```text
.github/workflows/ci.yml
```

- smoke-test компилирует и запускает XML parser.
- build собирает Axelor-проект через Docker image `gradle:7.6.4-jdk11`.

## Остановка Docker-окружения

```bash
docker compose down
```

Удалить PostgreSQL volume:

```bash
docker compose down -v
```

## Примечания

Axelor читает настройки из `axelor-config.properties`, внешнего файла через `AXELOR_CONFIG`, переменных `AXELOR_CONFIG_*` и system properties. В Docker Compose используется внешний конфиг:

```text
config/axelor-docker.properties
```
