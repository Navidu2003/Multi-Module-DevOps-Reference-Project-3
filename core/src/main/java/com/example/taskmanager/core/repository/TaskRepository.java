package com.example.taskmanager.core.repository;

import com.example.taskmanager.core.model.Task;
import java.util.List;
import java.util.Optional;

/**
 * Storage abstraction for tasks. Swap {@link InMemoryTaskRepository} for a
 * JDBC/JPA-backed implementation without touching {@code TaskService}.
 */
public interface TaskRepository {

    Task save(Task task);

    Optional<Task> findById(String id);

    List<Task> findAll();

    void deleteById(String id);
}
