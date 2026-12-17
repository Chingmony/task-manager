package com.example.taskmanager.controller;

import com.example.taskmanager.dto.TaskRequest;
import com.example.taskmanager.dto.TaskResponse;
import com.example.taskmanager.entity.TaskStatus;
import com.example.taskmanager.service.TaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tasks")
@Tag(name = "Tasks", description = "Task management endpoints")
public class TaskController {

    private final TaskService taskService; // depends on the interface, not the implementation

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED) // 201
    @Operation(summary = "Create a task")
    public TaskResponse create(@Valid @RequestBody TaskRequest request) {
        return taskService.create(request);
    }

    @GetMapping
    @Operation(summary = "Get all tasks")
    public List<TaskResponse> getAll() {
        return taskService.getAll();
    }

    // Literal paths like /search and /status/{status} win over the /{id} pattern, so there is no clash
    @GetMapping("/search")
    @Operation(summary = "Search tasks by title (case-insensitive, partial match)")
    public List<TaskResponse> search(@RequestParam String title) {
        return taskService.searchByTitle(title);
    }

    @GetMapping("/status/{status}")
    @Operation(summary = "Filter tasks by status")
    public List<TaskResponse> getByStatus(@PathVariable TaskStatus status) {
        return taskService.getByStatus(status);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a task by id")
    public TaskResponse getById(@PathVariable Long id) {
        return taskService.getById(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a task (full replacement)")
    public TaskResponse update(@PathVariable Long id, @Valid @RequestBody TaskRequest request) {
        return taskService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT) // 204, empty body
    @Operation(summary = "Delete a task")
    public void delete(@PathVariable Long id) {
        taskService.delete(id);
    }
}
