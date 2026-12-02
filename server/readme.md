# Server

## Purpose
The `server/` directory contains the backend part of Gym CRM, responsible for the overall business functionality of the system.

## Responsibilities
- Provide the core functionality of Gym CRM.
- Manage the main business processes.
- Serve as the central backend component of the system.
- Coordinate with other services when necessary.

## Scope
The server represents the main backend application of Gym CRM. It is designed to support the system's core operations while allowing additional independent services to be introduced as the project evolves.

## Testing
Tests use JUnit 5 and require a JDK 17+ (compiler, not only a JRE):

```shell
cd server
mvn test
```

## Architecture
N-layer structure under `com.zhurakv.gym_crm`:

- `GymCRMApplication` – entry point; starts the Spring context.
- `service` / `service/impl` – business logic (`TraineeService`, `TrainerService`, `TrainingService`, `UserService` for username/password generation).
- `core/repositories` / `infrastructure/repositories/in_memory` – data access over shared in-memory storage with one namespace per entity; seeders load `resources/seed/*` on startup.
- `core/models` – `User`, `Trainee`, `Trainer`, `Training`.
