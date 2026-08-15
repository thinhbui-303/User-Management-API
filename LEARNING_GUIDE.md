# Learning Guide: Architecture & Design Decisions

This document explains the "WHY" behind the architecture and library choices in this project. It serves as a guide for junior developers to understand industry best practices.

## 1. Why Package-by-Feature?

Instead of grouping all controllers together and all services together (package-by-layer), this project is structured into `auth`, `user`, and `shared`.
- **High Cohesion**: Everything related to a "User" is in one place. If you need to change user behavior, you don't jump across 5 different layer packages.
- **Scalability**: As the project grows, it becomes easier to split features into separate microservices.
- **Encapsulation**: Classes that are only used within a feature can be package-private, hiding implementation details from the rest of the application.

## 2. Why DTO + Mapper?

**Never expose your DB Entities directly to the API.**
- **Security**: Prevent "mass assignment" or over-posting vulnerabilities. Malicious users cannot send `{"role": "ADMIN"}` during registration if your `RegisterRequestDto` doesn't have a `role` field.
- **Separation of Concerns**: Your database schema can change without breaking the external API contract.
- **MapStruct**: Reduces boilerplate code by generating mapping logic at compile-time instead of runtime reflection.

## 3. Why is JWT Stateless?

A JSON Web Token (JWT) is essentially a signed JSON payload.
- **No Server Session**: The server does not keep a record of logged-in users in memory or a database. This makes the API extremely easy to scale across multiple servers because any server can validate the signature of the token.
- **Client-Side Logout**: Because the server doesn't store session state, a "logout" means the client simply deletes the token from its local storage. (For strict security, blacklisting DBs or short expiration + refresh tokens are used in real-world scenarios).

## 4. How the Spring Security Filter Chain Works

Spring Security operates as a chain of filters intercepting HTTP requests before they reach your Controllers.
1. `JwtAuthenticationFilter` runs once per request.
2. It checks for the `Authorization: Bearer <token>` header.
3. If valid, it extracts the username and sets a `UsernamePasswordAuthenticationToken` in the `SecurityContextHolder`.
4. This allows `@PreAuthorize` and services to know *who* is making the request.
5. If the request lacks a token and matches `/api/v1/auth/**`, `SecurityConfig` permits it. Otherwise, it throws a 401 Unauthorized.

## 5. How JPA Auditing Works

Fields like `createdAt` and `updatedBy` are extremely common across entities.
- We created an `Auditable` base class annotated with `@MappedSuperclass` and `@EntityListeners(AuditingEntityListener.class)`.
- Spring Data JPA automatically hooks into entity lifecycle events (PrePersist, PreUpdate) to populate `@CreatedDate` and `@LastModifiedDate`.
- `JpaAuditingConfig` provides an `AuditorAware` bean that reads the `SecurityContext` to figure out the current logged-in username for `@CreatedBy` and `@LastModifiedBy`.

## 6. How Pagination + Specification Works

Fetching all records from a DB is a bad idea in production.
- **Spring Pageable**: `PageRequest.of(page, size, sort)` automatically translates to `LIMIT` and `OFFSET` queries in SQL.
- **JpaSpecificationExecutor**: Allows us to construct complex, dynamic `WHERE` clauses (like searching by username OR email) programmatically without writing raw SQL. This is cleaner and more dynamic than heavily concatenated `@Query` strings.
- **PageResponse Wrapper**: We map the `Page<User>` to a `PageResponse<UserResponseDto>` because exposing the raw Spring `Page` object leaks framework-specific JSON structures to the client.
