package com.example.taskmanager.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.example.taskmanager.dto.TaskRequest;
import com.example.taskmanager.dto.TaskResponse;
import com.example.taskmanager.entity.Task;
import com.example.taskmanager.entity.TaskPriority;
import com.example.taskmanager.entity.TaskStatus;
import com.example.taskmanager.exception.ResourceNotFoundException;
import com.example.taskmanager.repository.TaskRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

// Pure unit test: no Spring, no database. The repository is a Mockito mock.
@ExtendWith(MockitoExtension.class)
class TaskServiceImplTest {

    @Mock
    private TaskRepository repository;

    @InjectMocks
    private TaskServiceImpl service;

    private final TaskRequest request =
            new TaskRequest("Write tests", "Cover the service", TaskStatus.TODO, TaskPriority.HIGH);

    private Task sampleTask() {
        return new Task("Write tests", "Cover the service", TaskStatus.TODO, TaskPriority.HIGH);
    }

    @Test
    void create_savesTaskAndReturnsResponse() {
        when(repository.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));

        TaskResponse response = service.create(request);

        assertThat(response.title()).isEqualTo("Write tests");
        assertThat(response.status()).isEqualTo(TaskStatus.TODO);
        verify(repository).save(any(Task.class));
    }

    @Test
    void getById_existingTask_returnsIt() {
        when(repository.findById(1L)).thenReturn(Optional.of(sampleTask()));

        assertThat(service.getById(1L).title()).isEqualTo("Write tests");
    }

    @Test
    void getById_missingTask_throwsNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void update_existingTask_changesFields() {
        Task existing = sampleTask();
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.saveAndFlush(existing)).thenReturn(existing);

        TaskRequest update = new TaskRequest("New title", "New desc",
                TaskStatus.COMPLETED, TaskPriority.LOW);
        TaskResponse response = service.update(1L, update);

        assertThat(response.title()).isEqualTo("New title");
        assertThat(response.status()).isEqualTo(TaskStatus.COMPLETED);
        assertThat(response.priority()).isEqualTo(TaskPriority.LOW);
    }

    @Test
    void update_missingTask_throwsNotFound() {
        when(repository.findById(5L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.update(5L, request))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(repository, never()).save(any());
    }

    @Test
    void delete_existingTask_deletesIt() {
        Task existing = sampleTask();
        when(repository.findById(1L)).thenReturn(Optional.of(existing));

        service.delete(1L);

        verify(repository).delete(existing);
    }

    @Test
    void delete_missingTask_throwsNotFound() {
        when(repository.findById(7L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.delete(7L)).isInstanceOf(ResourceNotFoundException.class);
        verify(repository, never()).delete(any());
    }

    @Test
    void getByStatus_returnsMatchingTasks() {
        when(repository.findByStatus(TaskStatus.TODO)).thenReturn(List.of(sampleTask()));

        assertThat(service.getByStatus(TaskStatus.TODO)).hasSize(1);
    }

    @Test
    void searchByTitle_returnsMatchingTasks() {
        when(repository.findByTitleContainingIgnoreCase("test")).thenReturn(List.of(sampleTask()));

        assertThat(service.searchByTitle("test")).extracting(TaskResponse::title)
                .containsExactly("Write tests");
    }
}
