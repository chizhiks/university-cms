# University Content Management System

A web-based content management system for running a university's day-to-day academic administration — students, teachers, faculties, departments, groups, subjects, room bookings, and class scheduling — with role-based access control.

## Why this project

The goal was to build a realistic multi-entity admin system end-to-end: a relational domain model with real relationships (teachers assigned to subjects, students grouped and scheduled into classes, rooms booked per session), role-based authorization instead of a single admin login, and server-rendered views — a deliberately different stack from a pure REST API project, to practice Spring MVC + Thymeleaf.

## Key Features

- **Role-based access control** — three roles (`ADMIN`, `TEACHER`, `STUDENT`), enforced at the endpoint level via Spring Security, not just hidden in the UI
- **Faculty & Department management** — the university's organizational structure
- **Student & Teacher management** — full profiles, tied to departments/groups
- **Group management** — organizing students into academic cohorts
- **Subject management** — the courses the university offers
- **Class scheduling** — assigning a subject, teacher, group, and room to a time slot (`ClassSession`), the central entity tying everything together
- **Room management** — physical spaces available for scheduling
- **Form-based authentication** — email/password login with BCrypt-hashed passwords

## Security Model

Spring Security enforces authorization server-side:

- `/admin/**` and user edit/delete endpoints require the `ADMIN` role
- All other application routes require authentication (any logged-in role)
- Login is a custom form (email + password, not the default Spring Security page)
- Passwords are hashed with BCrypt — never stored in plain text

## Tech Stack

| Category   | Technology                                             |
|-------------|-----------------------------------------------------------|
| Language   | Java                                                   |
| Framework  | Spring Framework (Spring MVC, Spring Web)              |
| Security   | Spring Security (form login, role-based authorization) |
| ORM        | Hibernate / Spring Data JPA                            |
| Database   | PostgreSQL                                             |
| Migrations | Flyway                                                  |
| View Layer | Thymeleaf, Bootstrap, HTML5, CSS3                       |
| Testing    | JUnit, Testcontainers                                   |

## Architecture

```
HTTP Request
     │
     ▼
Spring Security Filter Chain     ← authentication & role-based authorization
     │
     ▼
Controller                       ← StudentController, TeacherController, ScheduleController, etc.
     │
     ▼
Service                          ← business logic per domain
     │
     ▼
Repository                       ← Spring Data JPA repositories
     │
     ▼
PostgreSQL
```

Views are rendered server-side with Thymeleaf, styled with Bootstrap — no separate frontend framework.

## Project Structure

```
src/main/java/ua/foxminded/chyzhov/universitycms/
├── config/              # SecurityConfiguration, WebConfiguration
├── controller/          # StudentController, TeacherController, FacultyController,
│                         # DepartmentController, GroupController, RoomController,
│                         # ScheduleController, SubjectController, ClassSessionController,
│                         # UserController, LoginController, HomeController
├── entity/               # Student, Teacher, Faculty, Department, Group, Subject,
│                         # Room, ClassSession, User, Role
├── repository/           # Spring Data JPA repositories for each entity
└── service/              # Business logic per domain
```

## Testing

The project has both repository-level and full controller-level (HTTP integration) tests for every major domain: Student, Teacher, Faculty, Department, Group, Room, Schedule, Subject, ClassSession, and User.

## Running Locally

```bash
git clone https://github.com/chizhiks/university-cms.git
cd university-cms

docker compose up --build
```

One command builds the app image, starts PostgreSQL, waits for it to become healthy, then starts the app. Flyway applies the schema automatically on startup — no local Java, Maven, or PostgreSQL installation needed.

App runs on `http://localhost:8080`.

Tests (`mvn test`) spin up their own PostgreSQL via Testcontainers — Docker must be running.

## Author

Andrii Chyzhov
