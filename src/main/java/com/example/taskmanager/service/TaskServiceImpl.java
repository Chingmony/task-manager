package com.example.taskmanager.service;

import com.example.taskmanager.dto.TaskRequest;
import com.example.taskmanager.dto.TaskResponse;
import com.example.taskmanager.entity.Task;
import com.example.taskmanager.entity.TaskStatus;
import com.example.taskmanager.exception.ResourceNotFoundException;
import com.example.taskmanager.repository.TaskRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional // each public method runs in a DB transaction: all-or-nothing
public class TaskServiceImpl implements TaskService {

    private final TaskRepository repository;

    // Constructor injection: Spring passes the repository in. The field is final, and tests can pass a mock.
    public TaskServiceImpl(TaskRepository repository) {
        this.repository = repository;
    }

    @Override
    public TaskResponse create(TaskRequest request) {
        Task task = new Task(request.title(), request.description(),
                request.status(), request.priority());
        return toResponse(repository.save(task));
    }

    @Override
    @Transactional(readOnly = true) // lets Hibernate skip dirty-checking: a small optimisation
    public List<TaskResponse> getAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public TaskResponse getById(Long id) {
        return toResponse(findOrThrow(id));
    }

    @Override
    public TaskResponse update(Long id, TaskRequest request) {
        Task task = findOrThrow(id);
        task.setTitle(request.title());
        task.setDescription(request.description());
        task.setStatus(request.status());
        task.setPriority(request.priority());
        // The entity is "managed", so Hibernate would write the changes on commit. We flush now so that
        // @PreUpdate runs and updatedAt is already refreshed in the response we build below.
        return toResponse(repository.saveAndFlush(task));
    }

    @Override
    public void delete(Long id) {
        repository.delete(findOrThrow(id)); // 404 if it doesn't exist, instead of silently ignoring
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaskResponse> getByStatus(TaskStatus status) {
        return repository.findByStatus(status).stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaskResponse> searchByTitle(String keyword) {
        return repository.findByTitleContainingIgnoreCase(keyword).stream()
                .map(this::toResponse).toList();
    }

    private Task findOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id " + id));
    }

    // Entity -> DTO mapping lives here, so the entity never leaves the service layer
    private TaskResponse toResponse(Task t) {
        return new TaskResponse(t.getId(), t.getTitle(), t.getDescription(), t.getStatus(),
                t.getPriority(), t.getCreatedAt(), t.getUpdatedAt());
    }
}
