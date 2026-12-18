# Spring Boot E-Commerce Backend

A REST API for an e-commerce platform, developed as a personal project to improve my skills in Java and backend development.

## Technologies

- Java 25
- Spring Boot
- Spring Security
- MySQL
- Redis
- JWT
- Docker and Docker Compose
- Gradle
- JUnit 5, Mockito and Testcontainers

## Features

- User registration and authentication
- JWT access and refresh tokens
- Two-factor authentication via email
- Product and category management
- Guest and registered user shopping carts
- Order and stock management
- Role-based access control
- Email notifications

## Getting Started

### Requirements

- Docker
- Docker Compose

Copy `.env.example` to `.env` in the project root and configure the environment variables. Replace the JWT secret with a Base64-encoded secret of at least 32 random bytes and enter your SMTP credentials.

Start the application from the project root:

```bash
docker compose up --build -d
```

The backend is available at `http://localhost:8080`.

## Testing

The project includes unit tests with JUnit 5 and Mockito, as well as integration testing with Testcontainers.

Java 25 is required to run the Gradle build locally. Make sure Docker is running before executing the tests.

Run the following commands from the project root.

Linux / macOS:

```bash
cd Backend
./gradlew clean build
```

Windows:

```powershell
cd Backend
.\gradlew.bat clean build
```
