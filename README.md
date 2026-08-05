## Technology Stack

### Backend

* Java 17
* Spring Boot 3.4.0
* Spring Framework
* Spring MVC
* Spring Data JPA
* Spring Security
* Hibernate ORM
* Bean Validation

### Frontend

* Thymeleaf
* Thymeleaf Spring Security Extras
* Bootstrap 5
* Booksaw Template

### Database

* MySQL 8

### DevOps

* Docker
* Docker Compose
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

---

## Configuration

The application supports multiple runtime environments through Spring Profiles.

### Development

* `application-dev.properties`
* Local MySQL database
* Configuration loaded from `.env`

### Production

* `application-prod.properties`
* Docker deployment
* Database connection through `host.docker.internal`

### Testing

* `application-test.properties`
* Isolated test configuration
* Spring Security integration tests

---

## Docker

The application is fully containerized and can be started with Docker Compose.

```bash
docker compose up --build
```

Docker deployment includes:

* Spring Boot application container
* Production Spring profile
* Environment variables loaded from `.env`
* External shared Docker network

---

## Business Rules

* Only ACTIVE books can be reserved.
* Multiple users can reserve the same book.
* A user cannot reserve the same book more than once.
* Only authenticated users can create reservations.
* Every reservation automatically creates a transaction.
* Transactions simulate payments and provide an audit trail.
* Transaction records are read-only.
* Only users with the ADMIN role can access the administration area.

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

* BookService
* ReservationService
* Spring Security configuration
* Authentication rules
* Authorization rules
* Anonymous access
* Role-based access control
* Logout
* Protected endpoints
* Application context loading

Current result:

```text
Tests run: 17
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
* Automatic transaction creation
* Administration area
* Contact module with Mailtrap integration
* Docker support
* Spring Profiles
* Environment-based configuration
* Automated testing

**Status:** Production-ready monolithic application.

### Next Planned Improvement

Extract transaction management into a dedicated **BookNest Transactions Service** (`booknest-transactions-service`) microservice.