# PeopleDesk — Enterprise Employee Management System

A full-stack employee management application built with **Spring Boot 3**, **Spring Security 6**, **JWT**, **Spring Data JPA**, **MySQL**, and a responsive **HTML5/CSS3/JavaScript** frontend served by Spring Boot.

## Features

- Responsive sign-in and registration screens.
- Stateless JWT authentication and BCrypt password hashing.
- Role-based access control (`USER` and `ADMIN`).
- Employee CRUD REST endpoints (read access for authenticated users; write access for admins).
- Department listing and administrator department creation.
- Centralized REST error responses with `@RestControllerAdvice` and `@ExceptionHandler`.
- Interactive API documentation with Swagger UI / Springdoc OpenAPI.
- Postman collection for API testing.

## Technology stack

| Layer | Technology |
|---|---|
| Frontend | HTML5, CSS3, JavaScript (Fetch API) |
| Backend | Java 17+, Spring Boot 3.3.5, Spring Web |
| Security | Spring Security 6, JWT (JJWT 0.12.6), BCrypt |
| Persistence | Spring Data JPA, Hibernate, MySQL 8+ |
| API documentation | Springdoc OpenAPI 2.6.0 / Swagger UI |
| Build | Maven |

## Architecture

```text
Browser (PeopleDesk UI: HTML/CSS/JavaScript)
             |
             | HTTP + Authorization: Bearer <JWT>
             v
Spring Boot REST Controllers
  |-- AuthController (/api/auth)
  |-- EmployeeController (/api/employees)
  |-- DepartmentController (/api/departments)
  |-- AdminController (/api/admin)
             |
             v
Spring Security Filter Chain
  |-- JwtAuthenticationFilter
  |-- CustomUserDetailsService
  |-- BCrypt PasswordEncoder
             |
             v
Services / Spring Data JPA Repositories
             |
             v
          MySQL
```

The browser frontend is served from `src/main/resources/static`, so it and the API use the same origin. The JWT is sent in the `Authorization` header for protected API requests.

## Prerequisites

- JDK 17 or later (JDK 21 is supported).
- Maven 3.8+.
- MySQL Server 8+.

## Database and configuration

1. Start MySQL.
2. Create the database (or allow the JDBC URL to create it):

   ```sql
   CREATE DATABASE employee_management;
   ```
3. Configure the database password. Recommended: set an environment variable before starting the app.

   **Windows PowerShell:**
   ```powershell
   $env:DB_PASSWORD="your_mysql_password"
   ```

   **macOS / Linux:**
   ```bash
   export DB_PASSWORD="your_mysql_password"
   ```

   The application reads `DB_PASSWORD`; the local fallback in `application.properties` is only a placeholder. Do not commit real database credentials or production JWT secrets to GitHub. For deployment, set a strong private `JWT_SECRET` (Base64-encoded key of sufficient length).

Default datasource: `jdbc:mysql://localhost:3306/employee_management`  
Default database username: `root`  
Default application port: `8080`

## Run the application

From the directory containing `pom.xml` (the inner `EmployeeManagementAPI` folder):

```bash
mvn clean install
mvn spring-boot:run
```

Open the application:

- Frontend: http://localhost:8080/
- Swagger UI: http://localhost:8080/swagger-ui.html
- OpenAPI JSON: http://localhost:8080/v3/api-docs

## First-time usage and roles

1. Open the frontend and create an account. New public registrations are assigned the `USER` role.
2. Sign in. Standard users can view employee and department records.
3. Employee creation, editing, deletion, department creation, and `/api/admin/**` are restricted to `ADMIN`.
4. To promote a local test account, register it first, then run this SQL in MySQL:

   ```sql
   UPDATE app_users SET role = 'ADMIN' WHERE username = 'your_username';
   ```

5. Sign out and sign in again so the newly issued token reflects the updated role.

Do not expose a public ADMIN registration route. In a real deployment, provision administrator accounts through a controlled administrative process.

## REST API reference

| Method | Endpoint | Access | Description |
|---|---|---|---|
| POST | `/api/auth/register` | Public | Register a USER account |
| POST | `/api/auth/login` | Public | Authenticate and receive a JWT |
| GET | `/api/employees` | USER, ADMIN | List employees |
| GET | `/api/employees/{id}` | USER, ADMIN | Get one employee |
| POST | `/api/employees` | ADMIN | Create employee |
| PUT | `/api/employees/{id}` | ADMIN | Update employee |
| DELETE | `/api/employees/{id}` | ADMIN | Delete employee |
| GET | `/api/departments` | USER, ADMIN | List departments |
| GET | `/api/departments/{id}` | USER, ADMIN | Get one department |
| POST | `/api/departments` | ADMIN | Create department |
| DELETE | `/api/departments/{id}` | ADMIN | Delete department |
| GET | `/api/admin/dashboard` | ADMIN | Administrator-only endpoint |

### Example request bodies

Register / login:

```json
{"username":"demo.user","password":"Password123"}
```

Create department:

```json
{"name":"Engineering"}
```

Create or update employee:

```json
{
  "name":"Arun Kumar",
  "email":"arun@example.com",
  "designation":"Software Engineer",
  "departmentId":1
}
```

For protected endpoints, include:

```http
Authorization: Bearer <accessToken>
```

## Error handling

Validation failures, missing records, duplicate values, invalid credentials, and unexpected server errors are returned as JSON with a timestamp, HTTP status, error label, and readable message. `RestAuthenticationEntryPoint` and `RestAccessDeniedHandler` provide JSON responses for security-layer `401` and `403` errors.

Example validation response:

```json
{
  "timestamp":"2026-12-14T10:00:00Z",
  "status":400,
  "error":"Bad Request",
  "message":"email: must be a well-formed email address"
}
```

## Postman testing

Import `postman/Employee-Management-JWT.postman_collection.json` into Postman. Register and log in, then copy the returned `accessToken` into the collection's `token` variable to test protected endpoints.

## Project structure

```text
EmployeeManagementAPI/
├── src/main/java/com/example/employeemanagementapi/
│   ├── config/          # Spring Security and OpenAPI configuration
│   ├── controller/      # REST endpoints
│   ├── dto/             # Request and response DTOs
│   ├── entity/          # JPA entities and roles
│   ├── exception/       # Global and security exception handlers
│   ├── repository/      # Spring Data repositories
│   └── security/        # JWT filter, service, and user details
├── src/main/resources/
│   ├── static/index.html # Responsive frontend
│   └── application.properties
├── postman/             # API test collection
├── pom.xml
└── README.md
```

## Security notes

- Passwords are stored as BCrypt hashes, never as plain text.
- API authentication is stateless; the server does not create HTTP sessions.
- JWTs expire after the configured duration (`app.jwt.expiration-ms`, default 24 hours).
- Use HTTPS, private environment-managed secrets, a least-privilege database user, and a production-grade token storage strategy before deployment. The browser demo stores its token in local storage for simplicity; assess XSS risks before production use.

## Demo walkthrough checklist

1. Open the PeopleDesk home page.
2. Register a new account and sign in.
3. Show that a USER can view the employee directory.
4. Promote a demo account to ADMIN using the local SQL instruction, then sign in again.
5. Add a department and employee, edit an employee, and delete a test employee.
6. Open Swagger UI and demonstrate the documented endpoints.
7. Show a validation error and an unauthorized/forbidden response.
