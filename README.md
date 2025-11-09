## OrmFrameworkTask
Учебный проект по дисциплине "ORM-фреймворки для Java" для управления курсами, модулями, уроками и тд. В проекте определена модель 
данных из 15 сущностей, которые связаны между собой связями One-To-Many, Many-To-Many, One-To-One и образуют 16 таблиц в БД.

### Схема БД
![img.png](img.png)

### Технологический стек
- Java 17
- Spring Boot
- Spring Web
- Spring Data JPA
- PostgreSQL
- Docker
- Maven

### Запуск приложения
Перед запуском приложения необходимо в корте проекта создать файл `.env`, в котором 
будут определены переменные окружения для запуска приложения и работы с БД. Пример содержания файла `.env`:
```
POSTGRESQL_DB=test_dev_db
POSTGRESQL_USER=java
POSTGRESQL_PASSWORD=java
POSTGRESQL_LOCAL_PORT=15432
POSTGRESQL_DOCKER_PORT=5432
APP_LOCAL_PORT=8080
APP_DOCKER_PORT=8080
```
для запуска приложения необходимо запустить команду:
```
docker compose -f docker-compose-prod.yml up --build -d
```

### Архитектура приложения
- controller - REST API endpoints
- dto - Модели, которые возвращаются из controller
- enitty - Основные бизнес сущности приложения
- mapper - Мапперы для преобразования объектов enitty, dto, payload
- payload - Основные данные, которые принимаются в теле запросов у controller
- repository - Доступ к данным (Spring Data JPA)
- service - Бизнес-логика приложения

#### Профили приложения
- `local` - профиль для локальной разработки, в этом профиле в докер поднимается только БД
- `prod` - профиль для основного запуска приложения, в этом профиле в докер поднимается и БД, и приложение

### Эндпоинты

##### Курсы (Courses)
- GET `/api/courses` — Получить список всех курсов
- POST `/api/courses` — Создать новый курс
- GET `/api/courses/{id}` — Получить информацию о курсе по ID
- PUT `/api/courses/{id}` — Обновить данные курса по ID
- DELETE `/api/courses/{id}` — Удалить курс по ID

##### Уроки (Lessons)
- GET `/api/lessons` — Получить список всех уроков
- POST `/api/lessons` — Создать новый урок
- GET `/api/lessons/{id}` — Получить информацию об уроке по ID
- PUT `/api/lessons/{id}` — Обновить данные урока по ID
- DELETE `/api/lessons/{id}` — Удалить урок по ID

##### Модули (Modules)
- GET `/api/modules` — Получить список всех модулей
- POST `/api/modules` — Создать новый модуль
- GET `/api/modules/{id}` — Получить информацию о модуле по ID
- PUT `/api/modules/{id}` — Обновить данные модуля по ID
- DELETE `/api/modules/{id}` — Удалить модуль по ID

##### Пользователи (Users)
- GET `/api/users` — Получить список всех пользователей
- POST `/api/users` — Создать нового пользователя
- GET `/api/users/{id}` — Получить информацию о пользователе по ID
- PUT `/api/users/{id}` — Обновить данные пользователя по ID
- DELETE `/api/users/{id}` — Удалить пользователя по ID

##### Профили (Profiles)
- GET `/api/profiles` — Получить список всех профилей
- POST `/api/profiles` — Создать новый профиль
- GET `/api/profiles/{id}` — Получить профиль по ID
- PUT `/api/profiles/{id}` — Обновить данные профиля по ID
- DELETE `/api/profiles/{id}` — Удалить профиль по ID

##### Зачисления на курсы (Enrollments)
- GET `/api/enrollments` — Получить список всех зачислений
- POST `/api/enrollments` — Создать новое зачисление
- GET `/api/enrollment` — Получить информацию о зачислении (через тело запроса `EnrollmentPayload`)
- DELETE `/api/enrollment` — Удалить зачисление (через тело запроса `EnrollmentPayload`)

##### Тесты (Quizzes)
- GET `/api/quizzes` — Получить список всех тестов
- POST `/api/quizzes` — Создать новый тест
- GET `/api/quizzes/{id}` — Получить информацию о тесте по ID
- PUT `/api/quizzes/{id}` — Обновить данные теста по ID
- DELETE `/api/quizzes/{id}` — Удалить тест по ID

##### Вопросы (Questions)
- GET `/api/questions` — Получить список всех вопросов
- POST `/api/questions` — Создать новый вопрос
- GET `/api/questions/{id}` — Получить информацию о вопросе по ID
- PUT `/api/questions/{id}` — Обновить данные вопроса по ID
- DELETE `/api/questions/{id}` — Удалить вопрос по ID

##### Варианты ответов (Answer Options)
- GET `/api/answer-options` — Получить список всех вариантов ответов
- POST `/api/answer-options` — Создать новый вариант ответа
- GET `/api/answer-options/{id}` — Получить вариант ответа по ID
- PUT `/api/answer-options/{id}` — Обновить вариант ответа по ID
- DELETE `/api/answer-options/{id}` — Удалить вариант ответа по ID

##### Задания (Assignments)
- GET `/api/assignments` — Получить список всех заданий
- POST `/api/assignments` — Создать новое задание
- GET `/api/assignments/{id}` — Получить информацию о задании по ID
- PUT `/api/assignments/{id}` — Обновить данные задания по ID
- DELETE `/api/assignments/{id}` — Удалить задание по ID

##### Отправки заданий (Submissions)
- GET `/api/submissions` — Получить список всех отправок
- POST `/api/submissions` — Создать новую отправку задания
- GET `/api/submissions/{id}` — Получить информацию об отправке по ID
- PUT `/api/submissions/{id}` — Обновить данные отправки по ID
- DELETE `/api/submissions/{id}` — Удалить отправку по ID
- POST `/api/submissions/{id}/grade` — Выставить оценку за отправленное задание

##### Результаты тестов (Quiz Submissions)
- GET `/api/quiz-submissions` — Получить список всех результатов тестов
- POST `/api/quiz-submissions` — Создать новый результат (отправить тест на проверку)
- GET `/api/quiz-submissions/{id}` — Получить результат теста по ID
- PUT `/api/quiz-submissions/{id}` — Обновить данные результата теста по ID
- DELETE `/api/quiz-submissions/{id}` — Удалить результат теста по ID

##### Категории (Categories)
- GET `/api/categories` — Получить список всех категорий
- POST `/api/categories` — Создать новую категорию
- GET `/api/categories/{id}` — Получить информацию о категории по ID
- PUT `/api/categories/{id}` — Обновить данные категории по ID
- DELETE `/api/categories/{id}` — Удалить категорию по ID

##### Отзывы (Course Reviews)
- GET `/api/course-reviews` — Получить список всех отзывов
- POST `/api/course-reviews` — Оставить новый отзыв
- GET `/api/course-reviews/{id}` — Получить отзыв по ID
- PUT `/api/course-reviews/{id}` — Обновить отзыв по ID
- DELETE `/api/course-reviews/{id}` — Удалить отзыв по ID

##### Теги (Tags)
- GET `/api/tags` — Получить список всех тегов
- POST `/api/tags` — Создать новый тег
- GET `/api/tags/{id}` — Получить информацию о теге по ID
- PUT `/api/tags/{id}` — Обновить данные тега по ID
- DELETE `/api/tags/{id}` — Удалить тег по ID