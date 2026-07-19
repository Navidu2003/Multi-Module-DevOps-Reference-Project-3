package com.example.taskmanager.core.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.taskmanager.core.model.Task;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class InMemoryTaskRepositoryTest {

    private InMemoryTaskRepository repository;

    @BeforeEach
    void setUp() {
        repository = new InMemoryTaskRepository();
    }

    @Test
    void save_andFindById_roundTrips() {
        Task task = Task.createNew("Title", "desc");

        repository.save(task);

        assertThat(repository.findById(task.getId())).contains(task);
    }

    @Test
    void findById_unknownId_returnsEmpty() {
        assertThat(repository.findById("unknown")).isEmpty();
    }

    @Test
    void findAll_returnsAllSavedTasks() {
        repository.save(Task.createNew("A", ""));
        repository.save(Task.createNew("B", ""));

        assertThat(repository.findAll()).hasSize(2);
    }

    @Test
    void deleteById_removesTask() {
        Task task = Task.createNew("Title", "desc");
        repository.save(task);

        repository.deleteById(task.getId());

        assertThat(repository.findById(task.getId())).isEmpty();
    }
}
