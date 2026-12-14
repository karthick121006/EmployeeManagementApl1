# Employee Management API – Spring Security 6 + JWT

Spring Boot 3.3.5 / Java 17+ / Spring Data JPA / MySQL / Spring Security 6 / JJWT 0.12.6.

## 1. Configure MySQL

Create the database (or let the JDBC URL create it):

```sql
CREATE DATABASE employee_management;
```

Set the MySQL password in `src/main/resources/application.properties` by replacing `YOUR_MYSQL_PASSWORD`, or set the environment variable `DB_PASSWORD`. Never commit a real password to GitHub. The default JWT secret is for local development only; set a private `JWT_SECRET` for deployment.

## 2. Run

```bash
mvn clean spring-boot:run
```

Base URL: `http://localhost:8080`

## 3. Authentication flow

1. `POST /api/auth/register` – public. Body:
   ```json
   {"username":"harini","password":"Password123"}
   ```
   New registrations receive `USER` role. Password is stored with BCrypt.
2. `POST /api/auth/login` – public. Same JSON fields. Copy `accessToken` from the response.
3. For protected calls, set header `Authorization: Bearer <accessToken>`.

## 4. Authorization rules

- `/api/auth/**`: public.
- `GET /api/employees/**` and `GET /api/departments/**`: USER or ADMIN.
- Write operations under `/api/employees/**` and `/api/departments/**`: ADMIN only.
- `/api/admin/**`: ADMIN only.
- All other routes require authentication.

To promote a test account to ADMIN, first register it, then run in MySQL:

```sql
UPDATE app_users SET role='ADMIN' WHERE username='harini';
```

Log in again to receive a token with the updated role.

## 5. Employee and department examples

Create department (ADMIN token): `POST /api/departments`
```json
{"name":"Information Technology"}
```
Create employee (ADMIN token): `POST /api/employees`
```json
{"name":"Arun Kumar","email":"arun@example.com","designation":"Developer","departmentId":1}
```

## 6. Postman

Import `postman/Employee-Management-JWT.postman_collection.json`. Register and Login requests are included, plus protected employee/department/admin examples. After login, copy the `accessToken` into the collection variable `token` (or set it manually in collection variables).
