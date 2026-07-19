package com.example.taskmanager.core.model;

import java.time.Instant;
import java.util.Objects;

/**
 * Immutable domain model representing a single task.
 *
 * <p>Instances are created via {@link #createNew(String, String)} for brand-new
 * tasks, or {@link #withStatus(TaskStatus)} to derive an updated copy — the
 * class never mutates in place, which keeps it safe to share across threads.
 */
public final class Task {

    private final String id;
    private final String title;
    private final String description;
    private final TaskStatus status;
    private final Instant createdAt;

    private Task(String id, String title, String description, TaskStatus status, Instant createdAt) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.title = Objects.requireNonNull(title, "title must not be null");
        this.description = description == null ? "" : description;
        this.status = Objects.requireNonNull(status, "status must not be null");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt must not be null");

        if (title.isBlank()) {
            throw new IllegalArgumentException("title must not be blank");
        }
    }

    /**
     * Creates a brand-new task in {@link TaskStatus#TODO} status with a fresh id.
     */
    public static Task createNew(String title, String description) {
        return new Task(
                java.util.UUID.randomUUID().toString(),
                title,
                description,
                TaskStatus.TODO,
                Instant.now());
    }

    /**
     * Reconstructs a task with an explicit id/createdAt — used by repositories
     * when loading persisted data.
     */
    public static Task restore(String id, String title, String description, TaskStatus status, Instant createdAt) {
        return new Task(id, title, description, status, createdAt);
    }

    /**
     * Returns a copy of this task with a new status, leaving everything else unchanged.
     */
    public Task withStatus(TaskStatus newStatus) {
        return new Task(id, title, description, newStatus, createdAt);
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Task other)) {
            return false;
        }
        return id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return "Task{id='%s', title='%s', status=%s}".formatted(id, title, status);
    }
}
