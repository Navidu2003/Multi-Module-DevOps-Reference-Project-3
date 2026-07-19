# ---- Build stage --------------------------------------------------------
FROM eclipse-temurin:21-jdk-jammy AS build
WORKDIR /workspace

# Copy Gradle wrapper and build files first so dependency resolution is
# cached in its own Docker layer and isn't re-run on every source change.
COPY gradlew ./
COPY gradle ./gradle
COPY build.gradle.kts settings.gradle.kts gradle.properties ./
COPY core/build.gradle.kts core/build.gradle.kts
COPY app/build.gradle.kts app/build.gradle.kts
RUN chmod +x gradlew

# Now copy the rest of the sources and build the real application.
COPY config ./config
COPY core/src ./core/src
COPY app/src ./app/src

RUN ./gradlew --no-daemon :app:installDist -x test

# ---- Runtime stage -------------------------------------------------------
FROM eclipse-temurin:21-jre-jammy AS runtime

# Least-privilege: run as a dedicated non-root user, not root.
RUN groupadd --system app && useradd --system --gid app --home /app app
WORKDIR /app

COPY --from=build --chown=app:app /workspace/app/build/install/app ./

USER app
EXPOSE 8080
ENV PORT=8080

ENTRYPOINT ["./bin/app"]
