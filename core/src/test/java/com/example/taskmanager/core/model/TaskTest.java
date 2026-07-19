package com.example.taskmanager.core.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class TaskTest {

    @Test
    void createNew_startsInTodoWithGeneratedId() {
        Task task = Task.createNew("Title", "Description");

        assertThat(task.getId()).isNotBlank();
        assertThat(task.getStatus()).isEqualTo(TaskStatus.TODO);
        assertThat(task.getDescription()).isEqualTo("Description");
    }

    @Test
    void createNew_nullDescription_becomesEmptyString() {
        Task task = Task.createNew("Title", null);

        assertThat(task.getDescription()).isEmpty();
    }

    @Test
    void createNew_blankTitle_throws() {
        assertThatThrownBy(() -> Task.createNew("  ", "desc"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void withStatus_returnsNewInstanceWithoutMutatingOriginal() {
        Task original = Task.createNew("Title", "desc");
        Task updated = original.withStatus(TaskStatus.DONE);

        assertThat(original.getStatus()).isEqualTo(TaskStatus.TODO);
        assertThat(updated.getStatus()).isEqualTo(TaskStatus.DONE);
        assertThat(updated.getId()).isEqualTo(original.getId());
    }

    @Test
    void equality_isBasedOnIdOnly() {
        Task task = Task.createNew("Title", "desc");
        Task sameIdDifferentStatus = task.withStatus(TaskStatus.DONE);

        assertThat(task).isEqualTo(sameIdDifferentStatus);
        assertThat(task).hasSameHashCodeAs(sameIdDifferentStatus);
    }
}
