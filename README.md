# Java Task Manager — Gradle Multi-Module DevOps Reference Project

A production-style Java application built to demonstrate real DevOps
practices around Gradle: multi-module builds, centralized dependency
management, static analysis, test coverage, containerization, and a full
CI/CD pipeline — not just a "hello world" `build.gradle`.

The app itself is a small **Task Manager REST API** (create/list/update/delete
tasks), chosen because it's simple enough to read in five minutes but real
enough to need proper layering, tests, and a runtime.

---

## What this project demonstrates

| Goal | How it's implemented |
|---|---|
| Automate Java builds with Gradle | Multi-module Gradle (Kotlin DSL) project, Gradle Wrapper checked in so builds are 100% reproducible without a local Gradle install |
| Manage dependencies efficiently | Centralized [version catalog](gradle/libs.versions.toml) (`gradle/libs.versions.toml`) — one place to bump a version, no drift between modules |
| Integrate CI/CD pipelines | GitHub Actions workflow: build → checkstyle → test → coverage → Docker build & push to GHCR |
| Streamline build & deployment | Multi-stage Dockerfile, `installDist` produces a ready-to-run distribution, image published automatically on push |
| Core DevOps principles | Static analysis gate (Checkstyle), automated test coverage (JaCoCo), non-root container user, artifact retention, semantic-version image tags |

---

## Project structure

```
java-gradle-devops-project/
├── README.md
├── LICENSE
├── .gitignore
├── .dockerignore
├── settings.gradle.kts
├── build.gradle.kts            # shared config: Java toolchain, Checkstyle, JaCoCo
├── gradle.properties
├── gradlew / gradlew.bat       # Gradle Wrapper — no local Gradle install required
├── gradle/
│   ├── wrapper/                # wrapper jar + properties (pinned to Gradle 8.11.1)
│   └── libs.versions.toml      # centralized dependency version catalog
├── config/
│   └── checkstyle/checkstyle.xml
├── core/                       # domain logic — zero web dependencies
│   ├── build.gradle.kts
│   └── src/
│       ├── main/java/com/example/taskmanager/core/
│       │   ├── model/          # Task, TaskStatus
│       │   ├── service/        # TaskService (business logic)
│       │   ├── repository/     # TaskRepository + InMemoryTaskRepository
│       │   └── exception/      # TaskNotFoundException
│       └── test/java/...       # JUnit 5 + AssertJ unit tests
├── app/                         # application entry point + REST layer
│   ├── build.gradle.kts
│   └── src/
│       ├── main/java/com/example/taskmanager/app/
│       │   ├── Main.java
│       │   └── http/TaskHttpHandler.java
│       └── test/java/...       # HTTP integration test
├── docker/
│   └── Dockerfile              # multi-stage: Gradle build -> slim JRE runtime
├── .github/workflows/
│   └── ci-cd.yml               # build, test, lint, coverage, Docker publish
└── docs/
    └── ARCHITECTURE.md
```

---

## Prerequisites

- **JDK 21** (the Gradle Wrapper will use whatever JDK is on your `PATH`, or
  you can point `JAVA_HOME` at one)
- No local Gradle install needed — that's the point of the wrapper
- Docker (optional, only needed if you want to build/run the container image)

---

## Running locally

```bash
git clone https://github.com/<your-username>/java-gradle-devops-project.git
cd java-gradle-devops-project

# Run the full build: compiles, runs Checkstyle, runs tests, generates coverage
./gradlew build

# Run the app directly (starts on port 8080 by default)
./gradlew :app:run
```

In another terminal:

```bash
# Create a task
curl -X POST http://localhost:8080/tasks \
  -H "Content-Type: application/json" \
  -d '{"title": "Ship feature", "description": "Deploy to prod"}'

# List tasks
curl http://localhost:8080/tasks

# Update status (id from the create response above)
curl -X PATCH http://localhost:8080/tasks/<id> \
  -H "Content-Type: application/json" \
  -d '{"status": "DONE"}'

# Delete a task
curl -X DELETE http://localhost:8080/tasks/<id>
```

### Useful Gradle tasks

```bash
./gradlew test                 # run all unit + integration tests
./gradlew jacocoTestReport      # generate coverage HTML at build/reports/jacoco/test/html/index.html
./gradlew checkstyleMain        # run static analysis on main sources
./gradlew :app:installDist      # produce a runnable distribution at app/build/install/app
./gradlew clean                 # wipe all build outputs
```

---

## Running with Docker

```bash
docker build -f docker/Dockerfile -t task-manager:local .
docker run --rm -p 8080:8080 task-manager:local
```

The image is a multi-stage build: Gradle compiles and packages the app in a
throwaway build stage, then only the resulting `installDist` output is copied
into a slim JRE runtime image, running as a non-root user.

---

## CI/CD pipeline

Every push and pull request triggers `.github/workflows/ci-cd.yml`:

1. **build-test-lint** — JDK 21 setup, Checkstyle, full test suite, JaCoCo
   coverage report (uploaded as a build artifact), then `./gradlew build`.
2. **docker-publish** — on pushes to `main` or version tags (`v1.2.3`), builds
   and pushes the Docker image to **GitHub Container Registry**
   (`ghcr.io/<owner>/<repo>`), tagged by commit SHA, branch, and semver.

No extra secrets to configure — it authenticates to GHCR using the
automatically-provided `GITHUB_TOKEN`.

To cut a release that publishes a versioned image:

```bash
git tag v1.0.0
git push origin v1.0.0
```

---

## Publish this project to your GitHub account

From inside `java-gradle-devops-project/`:

```bash
git init
git add .
git commit -m "Initial commit: Gradle multi-module Task Manager with CI/CD"
git branch -M main

# Create the empty repo on GitHub first (github.com -> New repository),
# do NOT initialize it with a README there, then:
git remote add origin https://github.com/<your-username>/java-gradle-devops-project.git
git push -u origin main
```

Using SSH instead of HTTPS:
```bash
git remote add origin git@github.com:<your-username>/java-gradle-devops-project.git
git push -u origin main
```

### After pushing

- Go to your repo's **Settings → Actions → General** and confirm Actions are
  enabled (they are by default for public repos).
- Watch the **Actions** tab — the CI/CD workflow will run automatically on
  this push.
- Once it succeeds, your Docker image will appear under your GitHub profile's
  **Packages** tab as `ghcr.io/<your-username>/java-gradle-devops-project`.
- Add repo topics for discoverability: `java`, `gradle`, `devops`, `ci-cd`,
  `docker`, `rest-api`.

---

## License

MIT — see [`LICENSE`](LICENSE).
