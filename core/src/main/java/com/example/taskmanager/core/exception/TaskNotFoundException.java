package com.example.taskmanager.core.exception;

/** Thrown when a task lookup by id finds nothing. */
public class TaskNotFoundException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public TaskNotFoundException(String taskId) {
        super("No task found with id '%s'".formatted(taskId));
    }
}
