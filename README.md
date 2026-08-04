# BookNest Advanced

BookNest Advanced is an online book reservation platform built with Spring Boot, Spring Security, and Thymeleaf as part of the SoftUni Spring Advanced course.

The application allows guests to browse books, authenticated users to reserve books and manage personal reservations, and administrators to manage users, books, reservations, and transactions through a protected administration area.

## Repository

https://github.com/asidorov72/spring-advanced-exam

---

## Application Entry Points

### Home Page

http://localhost:8098

### Administration Area

http://localhost:8098/admin

---

## Screenshots

### Home Page

![Home Page](src/main/resources/static/images/readme/home-page.png)

### Admin Dashboard

![Admin Dashboard](src/main/resources/static/images/readme/admin-dashboard.png)

---

## Features

### Authentication & Authorization

* User Registration
* Spring Security Login
* Spring Security Logout
* BCrypt Password Encoding
* Custom `UserDetailsService`
* Custom `BookNestUserDetails`
* Profile Editing
* Role-Based Access Control
* USER and ADMIN Roles
* Protected Application Routes
* Custom Access-Denied Page
* Thymeleaf Security Integration

### Book Management

* Browse Books
* Book Details Page
* Search Books
* Create Book
* Edit Book
* Delete Book
* ACTIVE and INACTIVE Book Statuses

### Reservations

* Reserve Books
* View Personal Reservations
* Duplicate Reservation Prevention
* Reservation History
* Current User Reservation Counter
* Authenticated-User-Only Reservation Creation

### Transactions

* Automatic Transaction Creation
* Transaction Monitoring
* Read-Only Transaction Records
* Simulated Payment History

### Administration

* ADMIN-Only Access
* Dashboard Statistics
* User Management
* Book Management
* Reservation Management
* Transaction Monitoring
* Dedicated Administration Top Bar
* Authenticated Username Display
* Logout Action
* Back to Public Site Link

### Contact Module

* Contact Form
* Email Delivery via Mailtrap

---

## Technology Stack

### Backend

* Java 17
* Spring Boot 3.4.0
* Spring Framework
* Spring MVC
* Spring Data JPA
* Spring Security
* Hibernate
* Bean Validation

### Frontend

* Thymeleaf
* Thymeleaf Spring Security Extras
* Bootstrap 5
* Booksaw Template

### Database

* MySQL

### Testing

* JUnit 5
* Mockito
* Spring Boot Test
* Spring Security Test
* MockMvc

### Build Tool

* Maven

---

## Security

Authentication and authorization are handled by Spring Security.

### Authentication

* Custom login page
* Authentication through `UserDetailsService`
* Custom authenticated principal
* BCrypt password verification
* Spring Security-managed session
* POST-based logout
* Login failure redirect

### Authorization

* Public access to home, login, registration, informational pages, and book browsing
* Authenticated access to personal reservations
* Authenticated access to book reservation operations
* ADMIN-only access to `/admin/**`
* Custom access-denied handling
* Role-based Thymeleaf rendering with `sec:authorize`
* Authenticated username rendering with `sec:authentication`

The previous custom `HttpSession` authentication and MVC authentication interceptor were removed.

---

## Business Rules

* Only ACTIVE books can be reserved.
* Multiple users can reserve the same book.
* The same user cannot reserve the same book more than once.
* Only authenticated users can create reservations.
* Every reservation automatically creates a transaction.
* Transactions are used to simulate payments and provide audit history.
* Transaction records are read-only.
* Only users with the ADMIN role can access the administration area.

---

## Test Accounts

### Administrator

```text
Username: admin
Password: admin123
Role: ADMIN