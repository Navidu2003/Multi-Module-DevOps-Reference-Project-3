package com.example.taskmanager.core.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.taskmanager.core.exception.TaskNotFoundException;
import com.example.taskmanager.core.model.Task;
import com.example.taskmanager.core.model.TaskStatus;
import com.example.taskmanager.core.repository.InMemoryTaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TaskServiceTest {

    private TaskService service;

    @BeforeEach
    void setUp() {
        service = new TaskService(new InMemoryTaskRepository());
    }

    @Test
    void createTask_persistsWithTodoStatus() {
        Task task = service.createTask("Write docs", "Document the API");

        assertThat(task.getStatus()).isEqualTo(TaskStatus.TODO);
        assertThat(task.getTitle()).isEqualTo("Write docs");
        assertThat(service.getTask(task.getId())).isEqualTo(task);
    }

    @Test
    void createTask_withBlankTitle_throws() {
        assertThatThrownBy(() -> service.createTask("   ", "desc"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void getTask_unknownId_throwsNotFound() {
        assertThatThrownBy(() -> service.getTask("does-not-exist"))
                .isInstanceOf(TaskNotFoundException.class)
                .hasMessageContaining("does-not-exist");
    }

    @Test
    void listTasks_returnsAllCreatedTasks() {
        service.createTask("Task 1", "");
        service.createTask("Task 2", "");

        assertThat(service.listTasks()).hasSize(2);
    }

    @Test
    void updateStatus_movesTaskThroughLifecycle() {
        Task task = service.createTask("Ship release", "");

        Task inProgress = service.updateStatus(task.getId(), TaskStatus.IN_PROGRESS);
        assertThat(inProgress.getStatus()).isEqualTo(TaskStatus.IN_PROGRESS);

        Task done = service.updateStatus(task.getId(), TaskStatus.DONE);
        assertThat(done.getStatus()).isEqualTo(TaskStatus.DONE);

        // Original reference is untouched — Task is immutable.
        assertThat(task.getStatus()).isEqualTo(TaskStatus.TODO);
    }

    @Test
    void deleteTask_removesIt() {
        Task task = service.createTask("Temp task", "");

        service.deleteTask(task.getId());

        assertThatThrownBy(() -> service.getTask(task.getId()))
                .isInstanceOf(TaskNotFoundException.class);
    }

    @Test
    void deleteTask_unknownId_throwsNotFound() {
        assertThatThrownBy(() -> service.deleteTask("missing"))
                .isInstanceOf(TaskNotFoundException.class);
    }
}
