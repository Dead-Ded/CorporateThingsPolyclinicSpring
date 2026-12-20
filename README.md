# Автор

Мусаилов Д.Р.
ПМИ: 6132-010402D

# Поликлиника - приложение на Spring

Практическая работа 2: веб-приложение с трехслойной архитектурой на Spring.
Предметная область - учет пациентов, врачей и палат поликлиники.
Модель и скрипт базы данных перенесены из лабораторной работы 1
(Jakarta EE + GlassFish): https://github.com/Dead-Ded/CorporateThingsEEGlass

## Стек

- Java 25
- Spring Boot (Spring MVC, Spring Data JPA)
- Hibernate (ORM)
- Thymeleaf (шаблоны)
- PostgreSQL
- Maven

## Модель данных

| Сущность | Таблица | Поля |
|---|---|---|
| Doctor | doctors | id, full_name, specialty |
| Room | rooms | id, room_number (уникальный), floor, capacity |
| Patient | patients | id, full_name, birth_date, doctor_id, room_id |

Связи: пациент ссылается на врача и палату (ManyToOne). При удалении врача
или палаты ссылки у пациентов обнуляются (ON DELETE SET NULL).

## Архитектура

Три слоя:

- данные: `model` (Java Beans с JPA-аннотациями) и `repository` (Spring Data JPA);
- логика: `service` (Spring Beans, бизнес-правила, транзакции);
- представление: `controller` (Spring MVC) и `templates` (Thymeleaf).

Контроллеры обращаются только к сервисам, сервисы - к репозиториям.

Соответствие заданиям:

| Задание | Где реализовано |
|---|---|
| 1. Модель и скрипт БД | `sql/schema.sql` |
| 2. Слой данных (Java Beans + Hibernate) | пакет `model`, настройки Hibernate в `application.properties` |
| 3. Бизнес-слой (Spring Beans) | пакет `service` |
| 4. Представление (Spring MVC) | пакет `controller`, шаблоны `templates` |
| 5. Запуск и проверка | раздел "Сборка и запуск" |

## Структура проекта

```
sql/schema.sql - создание и заполнение БД
src/main/java/ru/daniel/example/polyclinic/
    PolyclinicApplication.java - точка входа
    model/ - Doctor, Room, Patient
    repository/ - DoctorRepository, RoomRepository, PatientRepository
    service/ - DoctorService, RoomService, PatientService
    controller/ - IndexController, DoctorController, RoomController, PatientController
src/main/resources/
    application.properties - конфигурация
    static/css/style.css - стили
    templates/ - HTML-шаблоны Thymeleaf
```

## Возможности

- списки пациентов, врачей и палат;
- добавление, редактирование и удаление записей;
- назначение пациенту врача и палаты через выпадающие списки;
- бизнес-правила:
    - номер палаты уникален;
    - в палате не может быть больше пациентов, чем мест;
    - вместимость палаты нельзя уменьшить ниже текущего числа пациентов;
    - ФИО пациента/врача и номер палаты обязательны.

## Требования

- JDK 17+
- Maven 3.6.3+
- PostgreSQL

## Настройка базы данных

1. Создать базу:

```sql
CREATE DATABASE polyclinic;
```

2. Выполнить скрипт создания и заполнения:

```
psql -U postgres -d polyclinic -f sql/schema.sql
```

Повторный запуск скрипта пересоздает таблицы и возвращает исходные данные.

3. Параметры подключения лежат в `src/main/resources/application.properties`
   (по умолчанию localhost:5432, пользователь postgres, пароль [ДАННЫЕ УДАЛЕНЫ]).
   При необходимости их можно переопределить при запуске:

```
java -jar target/polyclinic-1.0-SNAPSHOT.jar --spring.datasource.password=secret
```

## Сборка и запуск

```
mvn clean package
java -jar target/polyclinic-1.0-SNAPSHOT.jar
```

Приложение работает со встроенным Tomcat, внешний сервер приложений не требуется.
Адрес: http://localhost:8080

Альтернативный запуск без сборки jar:

```
mvn spring-boot:run
```

## Скриншоты

![Главная страница](docs/img/index.png)
![Список пациентов](docs/img/patients.png)
![Форма пациента](docs/img/patients_form.png)
![Список докторов](docs/img/doctors.png)
![Форма доктора](docs/img/doctors_form.png)
![Список палат](docs/img/chambers.png)
![Форма палаты](docs/img/chambers_form.png)