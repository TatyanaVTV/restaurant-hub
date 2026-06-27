# Restaurant Hub API

Система управления ресторанами, городами и отзывами.  

**Технологии**: 
- Java 17 
- Spring Boot 3.5.3
- H2 in-memory
- Spring Data JPA
- Spring JDBC
- Lombok
- MapStruct
- Gradle (Kotlin DSL).  

REST API с версионированием (`/api/v1`).

---

## Запуск приложения

### Требования
- JDK 17+
- Gradle (встроенный wrapper используется)

### Шаги
1. Клонируйте репозиторий или распакуйте архив.
2. В корневой папке проекта выполните:

```./gradlew clean build bootRun```

3. После запуска приложение доступно по адресу:
   `http://localhost:8080`

4. H2-консоль:
    - URL: `http://localhost:8080/h2-console`
    - JDBC URL: `jdbc:h2:mem:restaurantdb`
    - User: `admin`
    - Password: `admin`
При необходимости, данные для подключения можно изменить в `application.yml`.

### Запуск тестов
``./gradlew test``

---

## Структура проекта

```
src/main/java/ru/vtvhw/spring/restauranthub/
├── RestaurantApplication.java         # @SpringBootApplication
├── controller/                        # REST-контроллеры (префикс /api/v1)
│   ├── CityController.java
│   ├── RestaurantController.java
│   └── VoteController.java
├── service/                           # интерфейсы и реализации
│   ├── CityService.java                
│   ├── RestaurantService.java
│   └── VoteService.java
│   └── impl/
│       └── CityServiceImpl.java
│       └── RestaurantServiceImpl.java
│       └── VoteServiceImpl.java
├── repository/                        # доступ к данным
│   ├── jpa/                           # Spring Data JPA (CRUD)
│   │   ├── CityRepository.java
│   │   ├── RestaurantRepository.java
│   │   └── VoteRepository.java
│   └── jdbc/                          # Spring JDBC (сложные запросы)
│       └── RestaurantJdbcRepository.java
├── entity/                            # JPA-сущности (Lombok @Builder, @Getter, @Setter)
│   ├── City.java
│   ├── Restaurant.java
│   └── Vote.java
├── dto/                               # объекты передачи данных
│   ├── CityDto.java
│   ├── RestaurantDto.java
│   ├── VoteDto.java
│   ├── CreateCityRequest.java
│   ├── CreateRestaurantRequest.java
│   ├── UpdateRestaurantRequest.java
│   └── CreateVoteRequest.java
├── mapper/                            # MapStruct-мапперы
│   ├── CityMapper.java
│   ├── RestaurantMapper.java
│   └── VoteMapper.java
└── exception/                         # кастомные исключения + глобальный обработчик
    ├── ResourceNotFoundException.java
    ├── InvalidRatingException.java
    └── GlobalExceptionHandler.java
```

---

## API Эндпоинты (базовый путь /api/v1)

### Города (City)
- `GET    /cities`                – получить все города
- `GET    /cities/{id}`           – получить город по ID
- `POST   /cities`                – создать город (тело: CreateCityRequest)
- `PUT    /cities/{id}`           – обновить город (тело: CreateCityRequest)
- `DELETE /cities/{id}`           – удалить город

### Рестораны (Restaurant)
- `GET    /restaurants`            – получить все рестораны
- `GET    /restaurants/{id}`       – получить ресторан по ID
- `GET    /restaurants/city/{cityId}` – получить рестораны в городе, отсортированные по рейтингу (убывание)
- `POST   /restaurants`            – создать ресторан (тело: CreateRestaurantRequest)
- `PUT    /restaurants/{id}`       – обновить ресторан (тело: UpdateRestaurantRequest)
- `DELETE /restaurants/{id}`       – удалить ресторан

### Отзывы (Review)
- `GET    /votes`                – получить все отзывы
- `GET    /votes/{id}`           – получить отзыв по ID
- `POST   /votes/restaurant/{restaurantId}/add` – добавить отзыв к ресторану (тело: CreateReviewRequest)
- `PUT    /votes/{id}`           – обновить отзыв (тело: CreateReviewRequest)
- `DELETE /votes/{id}`           – удалить отзыв

---

## Особенности реализации

- **Два подхода к БД**
  - Spring Data JPA для базовых CRUD
  - Spring JDBC (JdbcTemplate) для сложного запроса с сортировкой
- **Сервисы**: 
  - интерфейсы и отдельные реализации (IoC/DI)
- **Lombok**: 
  - сокращает бойлерплейт (`@Getter`, `@Setter`, `@Builder`, `@NoArgsConstructor`, `@AllArgsConstructor`).
- **MapStruct**: 
  - отдельные мапперы для каждой сущности (`CityMapper`, `RestaurantMapper`, `ReviewMapper`), внедряются как Spring-бины.
- **Валидация**: 
  - на уровне DTO запросов (`@NotBlank`, `@NotNull`, `@DecimalMin`, `@DecimalMax`).
- **Исключения**: 
  - кастомные классы с приватными конструкторами и статическими фабричными методами (например, `ResourceNotFoundException.restaurantNotFound(id)`). 
  - Глобальный обработчик возвращает JSON с HTTP-статусами (**404**, **400**).
- **Автоматический пересчёт рейтинга**: 
  - при добавлении или обновлении отзыва вызывается метод `recalculateAverageRating()` у ресторана.

---

## Тестирование

- **Юнит-тесты сервисов** 
  - `CityServiceTest`, `RestaurantServiceTest`, `VoteServiceTest`) с использованием `JUnit 5` и `Mockito` покрывают все публичные методы, включая исключения и ветвления.
- **Интеграционный тест репозитория**
  - `RestaurantJdbcRepositoryTest` с `@DataJpaTest` проверяет реальный SQL-запрос и маппинг.
- **Тесты контроллеров**
  - `CityControllerTest`, `RestaurantControllerTest`, `VoteControllerTest`) с `@WebMvcTest` и `MockMvc` проверяют HTTP-статусы, валидацию, обработку ошибок и структуру JSON-ответов.

Для запуска всех тестов: ```./gradlew test```.

---

## Сборка и зависимости (`build.gradle.kts`)

Основные зависимости:
- Spring Boot Starter Web, Data JPA, JDBC, Validation
- H2 Database (runtime)
- Lombok (compileOnly + annotationProcessor)
- MapStruct (implementation + annotationProcessor)
- Mockito, JUnit (test)

Полный файл сборки доступен в корне проекта.
