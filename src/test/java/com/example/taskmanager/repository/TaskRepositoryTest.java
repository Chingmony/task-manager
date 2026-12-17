package com.example.taskmanager.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.taskmanager.entity.Task;
import com.example.taskmanager.entity.TaskPriority;
import com.example.taskmanager.entity.TaskStatus;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

// Integration test against a real (embedded H2) database. Each test is rolled back automatically.
@DataJpaTest
class TaskRepositoryTest {

    @Autowired
    private TaskRepository repository;

    @BeforeEach
    void setUp() {
        repository.save(new Task("Buy groceries", "Milk", TaskStatus.TODO, TaskPriority.LOW));
        repository.save(new Task("Write report", "Q4", TaskStatus.IN_PROGRESS, TaskPriority.HIGH));
        repository.save(new Task("Write tests", "JUnit", TaskStatus.TODO, TaskPriority.MEDIUM));
    }

    @Test
    void save_generatesIdAndTimestamps() {
        Task saved = repository.save(new Task("New", "d", TaskStatus.TODO, TaskPriority.LOW));

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getCreatedAt()).isNotNull();
        assertThat(saved.getUpdatedAt()).isNotNull();
    }

    @Test
    void findByStatus_returnsOnlyMatching() {
        List<Task> todo = repository.findByStatus(TaskStatus.TODO);

        assertThat(todo).hasSize(2).allMatch(t -> t.getStatus() == TaskStatus.TODO);
        assertThat(repository.findByStatus(TaskStatus.COMPLETED)).isEmpty();
    }

    @Test
    void findByTitleContainingIgnoreCase_matchesPartialAndCaseInsensitive() {
        List<Task> result = repository.findByTitleContainingIgnoreCase("WRITE");

        assertThat(result).extracting(Task::getTitle)
                .containsExactlyInAnyOrder("Write report", "Write tests");
    }

    @Test
    void findById_missing_returnsEmpty() {
        assertThat(repository.findById(9999L)).isEmpty();
    }

    @Test
    void deleteById_removesTask() {
        Task task = repository.findByStatus(TaskStatus.IN_PROGRESS).get(0);

        repository.deleteById(task.getId());

        assertThat(repository.findById(task.getId())).isEmpty();
    }
}
