# Architecture

## Module layout

```
java-gradle-devops-project/
├── core/    -- pure domain + business logic, zero web dependencies
└── app/     -- application entry point + REST layer, depends on core
```

Splitting business logic (`core`) from the delivery mechanism (`app`) is a
deliberate choice, not just folder tidiness:

- `core` has **no HTTP, no JSON library dependency at compile time** for its
  own logic — `TaskService` and `Task` are plain Java, trivially unit-tested
  without spinning up a server.
- `app` depends on `core`, adds Jackson for JSON and the JDK's built-in
  `HttpServer` for the transport layer. If you swapped the REST layer for a
  CLI, a message-queue consumer, or a gRPC service, `core` would not need to
  change at all.
- `TaskRepository` is an interface; `InMemoryTaskRepository` is the only
  implementation today, but a JDBC- or JPA-backed implementation could be
  dropped in behind the same interface without touching `TaskService`.

## Why the JDK's built-in `HttpServer` instead of Spring Boot

This project intentionally keeps the web layer minimal so the whole thing
builds and runs with exactly two runtime dependencies (`jackson-databind`,
`jackson-datatype-jsr310`). That keeps the Gradle dependency graph, the
Docker image, and the CI pipeline easy to reason about — the same
`TaskService`/`TaskRepository` design would map directly onto Spring Boot,
Micronaut, or Javalin if you wanted a fuller framework later; only the `app`
module would change.

## REST API

| Method | Path          | Description                          |
|--------|---------------|---------------------------------------|
| GET    | `/tasks`      | List all tasks                        |
| POST   | `/tasks`      | Create a task (`title`, `description`)|
| GET    | `/tasks/{id}` | Fetch one task                        |
| PATCH  | `/tasks/{id}` | Update status (`status`)              |
| DELETE | `/tasks/{id}` | Delete a task                         |

## Build & quality gates

- **Checkstyle** (`config/checkstyle/checkstyle.xml`) runs on every build and
  fails on unused imports, missing braces, star imports, and style
  violations — `maxWarnings = 0` in the root `build.gradle.kts` means the
  build fails rather than just warns.
- **JaCoCo** produces HTML + XML coverage reports per module
  (`build/reports/jacoco/test/html/index.html`) after every test run.
- **Gradle version catalog** (`gradle/libs.versions.toml`) centralizes every
  dependency version in one file so `core` and `app` can't drift out of sync,
  and upgrading a library is a one-line change.

## CI/CD pipeline

`.github/workflows/ci-cd.yml` runs on every push and pull request:

1. **build-test-lint** — sets up JDK 21 + Gradle, runs Checkstyle, runs the
   full test suite, uploads test and coverage reports as build artifacts,
   then builds the distributable with `./gradlew build`.
2. **docker-publish** — (push events only, not PRs) builds the multi-stage
   Docker image and pushes it to GitHub Container Registry
   (`ghcr.io/<owner>/<repo>`), tagged with the commit SHA, branch name, and
   semver tag when applicable.

This mirrors a realistic continuous-delivery setup: every change is verified
before merge, and every push to `main` (or a version tag) produces a
deployable, versioned container image automatically.
