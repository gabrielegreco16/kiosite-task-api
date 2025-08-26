# 📌 Task Management REST API

A RESTful API built with Java and Spring Boot to manage tasks in a SaaS-style application. It includes basic authentication, input validation, business rules enforcement, pagination, and auto-generated documentation via Swagger.

---

## 🚀 Technologies Used

- Java 17
- Spring Boot 3
- Spring Security
- Spring Data JPA
- H2 (in-memory database)
- Swagger UI (`springdoc-openapi`)
- JUnit 5 + MockMvc (testing)

---

## 📦 Available Endpoints

| Method | Endpoint         | Description                        | Allowed Roles             |
|--------|------------------|------------------------------------|---------------------------|
| POST   | `/tasks`         | Create a new task                  | `USER`, `MANAGER`, `ADMIN` |
| GET    | `/tasks`         | List tasks (with pagination/filter)| `USER`, `MANAGER`, `ADMIN` |
| GET    | `/tasks/{id}`    | Retrieve task by ID                | `USER`, `MANAGER`, `ADMIN` |
| PUT    | `/tasks/{id}`    | Update an existing task            | `MANAGER`, `ADMIN`         |
| DELETE | `/tasks/{id}`    | Delete a task                      | `ADMIN`                    |

### 🔒 Authenticated Roles

All /tasks requests use Basic Auth with the following credentials:

| Username  | Password      | Role         |
|-----------|---------------|--------------|
| `user`    | `userpass`    | `ROLE_USER`  |
| `manager` | `managerpass` | `ROLE_MANAGER` |
| `admin`   | `adminpass`   | `ROLE_ADMIN` |

---


## 📦 To run the application

mvn spring-boot:run

## 📦 Swagger UI

(http://localhost:8080/swagger-ui/index.html#/)

---

## 🧠 Task Model

```json
{
  "id": "UUID",
  "title": "string (required, max 100 characters)",
  "description": "string (optional)",
  "status": "PENDING | IN_PROGRESS | DONE",
  "createdAt": "timestamp",
  "updatedAt": "timestamp"
}
