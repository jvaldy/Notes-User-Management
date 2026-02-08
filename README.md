# User Management Application

A secure user management web application built with Java 17 and Spring Boot.  
The project uses session-based authentication (Spring Security form login), role-based authorization, and a protected Notes module with owner-only access.

---

## Table of Contents

- [Features](#features)
- [Tech Stack](#tech-stack)
- [Project Structure](#project-structure)
- [Requirements](#requirements)
- [Configuration](#configuration)
- [Run the Project](#run-the-project)
- [Run Tests](#run-tests)
- [Database](#database)
- [Authentication & Authorization](#authentication--authorization)
- [Security Hardening](#security-hardening)
- [Useful URLs](#useful-urls)
- [Troubleshooting](#troubleshooting)

---

## Features

### Authentication (Session-based)
- Spring Security **form login**
- Server-side **HTTP session** management
- Session cookie: **JSESSIONID**
- Passwords stored as **BCrypt hashes** (no plaintext passwords)

### Authorization (Role-based)
- `ROLE_USER`: access to Notes
- `ROLE_ADMIN`: access to Admin area (`/admin/**`)
- Custom Access Denied handling (`/access-denied`)

### Notes (Protected Resource)
- Notes CRUD for authenticated users
- **Owner-only access**: a user can only manage their own notes
- JDBC **prepared statements** for secure SQL queries (injection-resistant)

### Registration
- Public registration page (`/register`)
- DTO validation:
    - email format validation
    - minimum password length
    - confirm password field

### Security Hardening
- Security headers:
    - `X-Content-Type-Options: nosniff`
    - `X-Frame-Options: DENY`
    - `Content-Security-Policy`
    - `Referrer-Policy`
- Session hardening:
    - session fixation protection (`migrateSession`)
    - invalid session redirect (`/login?expired=true`)
    - max 1 concurrent session per user
- Login rate limiting (brute-force mitigation):
    - returns **HTTP 429** when blocked
    - key based on `ip|email`

---

## Tech Stack

- Java 17
- Spring Boot
- Spring Web (MVC)
- Spring Security
- Spring Data JPA
- Thymeleaf
- JDBC (JdbcTemplate / prepared statements)
- Flyway (migrations)
- SQLite
- Maven (Maven Wrapper included)

---

## Project Structure

Typical folders:

- `src/main/java/.../config`  
  Spring Security configuration and related beans.

- `src/main/java/.../controller`  
  MVC controllers (login/register/notes/admin).

- `src/main/java/.../dto`  
  DTOs with validation annotations.

- `src/main/java/.../model`  
  JPA entities.

- `src/main/java/.../repository`  
  Data access: JPA repositories and JDBC repositories.

- `src/main/java/.../security`  
  Security filters, loggers, and rate limiting components.

- `src/main/resources/templates`  
  Thymeleaf templates (`login.html`, `register.html`, `notes.html`, etc.).

- `src/main/resources/db/migration`  
  Flyway migration scripts.

---

## Requirements

- Java 17 installed  
  Check:
  ```bash
  java -version
- No global Maven installation required
  This project includes Maven Wrapper (mvnw, mvnw.cmd).

Configuration
Server Port

The port is defined in:

src/main/resources/application.properties
server.port=8081

Run the Project

From the project root (where pom.xml is located):

Windows PowerShell
.\mvnw spring-boot:run

Linux/macOS
./mvnw spring-boot:run


Open:

http://localhost:8081/login

Run Tests
Windows PowerShell
.\mvnw clean test

Linux/macOS
./mvnw clean test

Database

SQLite is used as the database engine.

Flyway manages the schema and migrations automatically at startup.

Migrations are stored in:

src/main/resources/db/migration


To inspect the SQLite database, you can use:

DB Browser for SQLite

Authentication & Authorization
Login (Session ID, not JWT)

This project uses session-based authentication.

On successful login:

Spring Security creates a server session

The browser receives a cookie JSESSIONID

Roles

ROLE_USER: /notes/**

ROLE_ADMIN: /admin/**

Access Denied

If a user is authenticated but does not have permissions:

redirected to /access-denied

Security Hardening
Security Headers

Validate in browser DevTools:

Open DevTools → Network

Select a request (e.g. /login or /notes)

Check Response Headers

Expected headers include:

X-Content-Type-Options: nosniff

X-Frame-Options: DENY

Content-Security-Policy: ...

Referrer-Policy: strict-origin-when-cross-origin

Session Cookie

Validate in DevTools → Application → Cookies:

JSESSIONID

HttpOnly

SameSite=Lax

Secure=false in HTTP (local dev)

Login Rate Limiting

When too many failed login attempts occur for the same key ip|email,
login requests are blocked and return:

HTTP status: 429 Too Many Requests

message: Too many login attempts. Try again later.

Useful URLs

Public:

/login

/register

/hello (if enabled)

Protected:

/notes

/admin

/access-denied

/logout

Troubleshooting
mvn is not recognized on Windows

Use the Maven Wrapper:

.\mvnw clean test

Flyway dependency issue

Use:

org.flywaydb:flyway-core
(not a removed Spring Boot starter)

Cookies not saved by Chrome

Ensure you are not in Incognito mode

Enable password saving in Chrome settings

Remove localhost from "Never saved" list if present


