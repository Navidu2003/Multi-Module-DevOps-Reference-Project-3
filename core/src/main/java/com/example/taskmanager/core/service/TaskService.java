package com.example.taskmanager.core.service;

import com.example.taskmanager.core.exception.TaskNotFoundException;
import com.example.taskmanager.core.model.Task;
import com.example.taskmanager.core.model.TaskStatus;
import com.example.taskmanager.core.repository.TaskRepository;
import java.util.List;
import java.util.Objects;

/**
 * Application-layer use cases for managing tasks. Depends only on the
 * {@link TaskRepository} abstraction, so it stays testable and storage-agnostic.
 */
public class TaskService {

    private final TaskRepository repository;

    public TaskService(TaskRepository repository) {
        this.repository = Objects.requireNonNull(repository, "repository must not be null");
    }

    public Task createTask(String title, String description) {
        return repository.save(Task.createNew(title, description));
    }

    public Task getTask(String id) {
        return repository.findById(id).orElseThrow(() -> new TaskNotFoundException(id));
    }

    public List<Task> listTasks() {
        return repository.findAll();
    }

    public Task updateStatus(String id, TaskStatus newStatus) {
        Task current = getTask(id);
        Task updated = current.withStatus(newStatus);
        return repository.save(updated);
    }

    public void deleteTask(String id) {
        // Ensure it exists first so callers get a clear 404-style error
        // instead of a silent no-op delete.
        getTask(id);
        repository.deleteById(id);
    }
}
