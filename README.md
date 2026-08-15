# User Management API

A production-ready Spring Boot mini-project demonstrating core backend engineering principles, structured via package-by-feature.

## Features

- **Authentication & Authorization**: Stateless JWT implementation. Register, Login, Logout.
- **User CRUD & Profile Management**: Listing users, fetching profiles, updating data.
- **Role-Based Access Control**: `ADMIN` vs `USER` privileges.
- **Pagination, Sorting, & Searching**: Handled via Spring Data JPA `Pageable` and `Specification`.
- **Global Error Handling**: Standardized API responses with a `@RestControllerAdvice`.

## Tech Stack

- Java 17
- Spring Boot 3.x
- Spring Security 6.x + JJWT
- Spring Data JPA + Hibernate
- MySQL
- MapStruct + Lombok
- SpringDoc OpenAPI (Swagger)
- Maven

## Database Setup

1. Make sure you have MySQL installed and running.
2. The `dev` profile expects a connection on `localhost:3306` with user `root` and password `root`.
3. The application will automatically create the database `user_management_db` if it doesn't exist, provided your MySQL instance allows it. Otherwise, create it manually:
   ```sql
   CREATE DATABASE user_management_db;
   ```

## How to Run

You can run the application directly using Maven wrapper or your IDE.

```bash
mvn clean install
mvn spring-boot:run
```

## API Documentation

Once the application is running, the OpenAPI/Swagger UI is accessible at:
[http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)

You can view all endpoints, expected payloads, and test them directly. Make sure to authenticate via the `/api/v1/auth/login` endpoint, retrieve the JWT, and click the `Authorize` button at the top of the Swagger UI.

## Postman / cURL Examples

**Register:**
```bash
curl -X POST http://localhost:8080/api/v1/auth/register \
-H "Content-Type: application/json" \
-d '{"username": "johndoe", "email": "john@example.com", "password": "password123", "fullName": "John Doe"}'
```

**Login:**
```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
-H "Content-Type: application/json" \
-d '{"username": "johndoe", "password": "password123"}'
```

**Get Current User Profile:**
```bash
curl -X GET http://localhost:8080/api/v1/users/me \
-H "Authorization: Bearer <YOUR_JWT_TOKEN>"
```
