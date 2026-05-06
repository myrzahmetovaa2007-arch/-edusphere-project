# Learning Platform

Учебный Java-проект: веб-платформа обучения на Spring Boot.

## Что уже есть

- Maven-проект Spring Boot.
- Публичная главная страница.
- Каталог курсов и страница курса.
- Сущности `Course` и `Lesson`.
- Сущность `UserAccount` и роли `STUDENT` / `ADMIN`.
- Репозитории Spring Data JPA.
- Стартовые данные в H2.
- Регистрация нового студента.
- Вход через пользователей, сохраненных в БД.
- Запись пользователя на курс.
- Профиль с разделом "Мои курсы".
- Страница урока и отметка урока как пройденного.
- Автоматическое обновление прогресса по курсу.
- CRUD курсов и уроков в админ-панели.
- Стартовые учетные записи:
  - `student@platform.local / student123`
  - `admin@platform.local / admin123`
- Рабочая админ-панель по адресу `/admin`.

## Технологии

- Java 17+
- Spring Boot 4
- Spring MVC
- Thymeleaf
- Spring Data JPA
- Spring Security
- H2 Database
- Maven

## Запуск

```bash
mvn spring-boot:run
```

В проекте добавлена Maven-настройка `--debug=false`, потому что в текущем окружении есть переменная `DEBUG`, которая иначе включает слишком подробные Spring-логи.

После запуска открой:

```text
http://localhost:8080
```

Консоль H2:

```text
http://localhost:8080/h2-console
```

Параметры подключения к H2:

```text
JDBC URL: jdbc:h2:mem:learning_platform
User Name: sa
Password:
```

## Ближайшие шаги

1. Добавить простые тесты по курсам.
2. Добавить тесты и CRUD для блоков тестирования.
