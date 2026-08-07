## Technology Stack

### Backend

* Java 17
* Spring Boot 3.4.0
* Spring Framework
* Spring MVC
* Spring Data JPA
* Spring Security
* Spring Cloud OpenFeign
* Hibernate ORM
* Bean Validation
* SLF4J / Logback
* Spring Cache
* Spring Scheduling

### Frontend

* Thymeleaf
* Thymeleaf Spring Security Extras
* Bootstrap 5
* Booksaw Template

### Database

* MySQL 8
* Separate databases for the main application and Transaction Service

### Architecture

* Microservice-based architecture
* REST communication between services using Spring Cloud OpenFeign
* DTO-based JSON communication
* Dedicated BookNest Transactions Service

### DevOps

* Docker
* Docker Compose
* Shared Docker network
* Spring Profiles (`dev`, `prod`, `test`)
* Environment-based Configuration (`.env`)

### Testing

* JUnit 5
* Mockito
* Spring Boot Test
* Spring Security Test
* MockMvc

### Build Tool

* Maven

---

## Microservice Architecture

Transaction management is extracted into a dedicated Spring Boot microservice.

The main BookNest application is responsible for:

* Authentication and authorization
* User management
* Book management
* Reservation management
* Administration area
* User interface

The BookNest Transactions Service is responsible for:

* Transaction creation
* Transaction storage
* Transaction retrieval
* Transaction deletion
* Transaction validation
* Transaction audit history

The applications communicate through REST using Spring Cloud OpenFeign.

### BookNest Transactions Service

Repository:

https://github.com/asidorov72/spring-advanced-exam-svc

Local service URL:

```text
http://localhost:8099
```

REST API base URL:

```text
http://localhost:8099/api/transactions
```

---

## Screenshots

### Home Page

![Home Page](src/main/resources/static/images/readme/home-page.png)

### My Reservations

![My Reservations](src/main/resources/static/images/readme/my-reservations.png)

### Admin Dashboard

![Admin Dashboard](src/main/resources/static/images/readme/admin-dashboard.png)

---

## Security

Authentication and authorization are implemented using Spring Security.

### Authentication

* Custom login page
* Custom `UserDetailsService`
* Custom `BookNestUserDetails`
* BCrypt password encoding
* Spring Security-managed session
* POST-based logout
* Login failure redirect

### Authorization

* Public access to the home page, login, registration, informational pages, and book catalog
* Authenticated access to reservation functionality
* ADMIN-only access to `/admin/**`
* Custom access-denied page (`/404`)
* Role-based Thymeleaf rendering using `sec:authorize`
* Authenticated username rendering using `sec:authentication`

The previous custom `HttpSession` authentication mechanism and MVC authentication interceptor were replaced with Spring Security.

### Transaction Service Authentication

Communication between BookNest Advanced and the BookNest Transactions Service is secured using an API key.

Implemented features:

* API authentication through the `X-API-KEY` request header
* API key loaded from environment variables
* Separate configuration for `dev`, `prod`, and `test` profiles
* Unauthorized requests return HTTP 401 (Unauthorized)

The BookNest Advanced application automatically includes the configured API key in all requests sent through the `TransactionFeignClient`.

---

## Exception Handling and Logging

The application uses centralized exception handling together with custom runtime exceptions.

Implemented custom exceptions:

* `BookNotFoundException`
* `BookNotAvailableException`
* `BookAlreadyReservedException`
* `ReservationNotFoundException`
* `UserNotFoundException`
* `UserAlreadyExistsException`
* `TransactionServiceException`

Implemented built-in Spring exception handling:

* `NoResourceFoundException`

All application exceptions are processed by a centralized `GlobalExceptionHandler`, which renders a common `errors.html` page.

The error page displays:

* HTTP status code
* HTTP error
* Exception message

Handled HTTP statuses include:

* `400 Bad Request`
* `404 Not Found`
* `409 Conflict`
* `502 Bad Gateway`

Application logging is implemented using SLF4J / Logback.

Logging covers:

* Book management
* Reservation management
* User management
* OpenFeign communication with the BookNest Transactions Service
* Transaction Service communication failures
* Global exception handling

Sensitive information such as passwords and API keys are never written to the application logs.

---

## Spring Cache

Caching is implemented using Spring Cache.

Implemented features:

* `@EnableCaching`
* `@Cacheable`
* `@CacheEvict`

Cached collections:

* Recently Added Books
* Featured Books
* Popular Books

The cache is automatically invalidated after:

* Book creation
* Book update
* Book deletion

This ensures that cached book collections always remain synchronized with the database.

---

## Spring Scheduling

The application uses Spring Scheduling for automatic cache maintenance.

Implemented features:

* `@EnableScheduling`
* `@Scheduled(cron = "0 0 3 * * *")`
* `@Scheduled(initialDelay = 30000, fixedDelay = 300000)`

Scheduled tasks:

### Daily Cache Cleanup

Runs every day at **03:00**.

Responsibilities:

* clears `recentBooks`
* clears `featuredBooks`
* clears `popularBooks`

### Automatic Cache Warm-up

Runs:

* 30 seconds after application startup
* every 5 minutes after the previous execution finishes

Responsibilities:

* preloads Recently Added Books
* preloads Featured Books
* preloads Popular Books

This ensures that frequently accessed book collections remain cached and available with minimal database access.

---

## Configuration

The application supports multiple runtime environments through Spring Profiles.

### Development

* `application-dev.properties`
* Local MySQL databases
* Transaction Service available at `http://localhost:8099`
* Configuration loaded from `.env`
* Transaction Service API key loaded from `.env`

### Production

* `application-prod.properties`
* Docker deployment
* Database connection through `host.docker.internal`
* Communication with the Transaction Service through the shared Docker network
* Transaction Service API key loaded from environment variables

### Testing

* `application-test.properties`
* Isolated test configuration
* Spring Security integration tests
* Mocked TransactionFeignClient in application integration tests
* TransactionFeignClient integration tests

---

## Docker

The application is fully containerized and can be started with Docker Compose.

```bash
docker compose up --build
```

Docker deployment includes:

* BookNest Advanced application container
* BookNest Transactions Service container
* Production Spring profiles
* Environment variables loaded from `.env`
* Shared Docker network

The services are available at:

```text
BookNest Advanced:              http://localhost:8098
BookNest Transactions Service:  http://localhost:8099
```

---

## Business Rules

* Only ACTIVE books can be reserved.
* Multiple users can reserve the same book.
* A user cannot reserve the same book more than once.
* Only authenticated users can create reservations.
* Every reservation automatically sends a transaction request to the BookNest Transactions Service.
* The reservation is stored in the main BookNest database.
* The related transaction is stored in the dedicated transactions database.
* Transactions simulate payments and provide an audit trail.
* Transaction records are read-only.
* Deleting a reservation also deletes its related transaction through the Transaction Service API.
* Only users with the ADMIN role can access the administration area.

---

## Transaction Service API

The BookNest Transactions Service exposes the following endpoints:

```text
POST   /api/transactions
GET    /api/transactions
GET    /api/transactions/{id}
DELETE /api/transactions/reservation/{reservationId}
```

The main application accesses these endpoints through Spring Cloud OpenFeign to:

* Create a transaction after a successful reservation
* Display transactions in the administration area
* Retrieve the transaction count for the administration dashboard
* Delete a transaction when its reservation is deleted

All requests sent to the Transaction Service include the `X-API-KEY` request header for service-to-service authentication.

---

## Test Accounts

### Administrator

```text
Username: admin
Password: admin123
Role: ADMIN
```

### User

```text
Username: user
Password: user123
Role: USER
```

---

## Automated Tests

The project includes unit and integration tests covering:

* Book and reservation services
* Transaction Service OpenFeign client
* Transaction management
* Spring Security configuration
* Authentication
* Authorization
* Anonymous access
* Role-based access control
* Logout
* Protected endpoints
* Custom exception handling
* Application context loading

Current result:

```text
Tests run: 26
Failures: 0
Errors: 0
Skipped: 0

BUILD SUCCESS
```

---

## Project Status

Implemented:

* Spring Security authentication and authorization
* User management
* Book management
* Reservation management
* Spring Cache
* Spring Scheduling
* Dedicated transaction microservice
* REST communication through Spring Cloud OpenFeign
* X-API-KEY authentication between microservices
* Transaction Management controller tests
* Transaction Service OpenFeign client tests
* Separate transaction database
* Automatic transaction creation
* Automatic transaction deletion
* Transaction retrieval
* Administration area
* Contact module with Mailtrap integration
* Docker support
* Shared Docker network
* Spring Profiles
* Environment-based configuration
* Automated testing
* Custom runtime exceptions
* Built-in Spring exception handling
* Centralized exception handling
* Dynamic error page
* Application logging

Current automated test result:

```text
Tests run: 26
Failures: 0
Errors: 0
Skipped: 0

BUILD SUCCESS
```

**Status:** Production-ready microservice-based application with Spring Security, Spring Cache, Spring Scheduling, Spring Cloud OpenFeign, centralized exception handling, and automated testing.

The solution consists of two Spring Boot applications:

* **BookNest Advanced** — main web application
* **BookNest Transactions Service** — dedicated transaction microservice