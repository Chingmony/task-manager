package com.example.taskmanager.service;

import com.example.taskmanager.dto.TaskRequest;
import com.example.taskmanager.dto.TaskResponse;
import com.example.taskmanager.entity.TaskStatus;
import java.util.List;

/** The contract the controller depends on (not the implementation). */
public interface TaskService {

    TaskResponse create(TaskRequest request);

    List<TaskResponse> getAll();

    TaskResponse getById(Long id);

    TaskResponse update(Long id, TaskRequest request);

    void delete(Long id);

    List<TaskResponse> getByStatus(TaskStatus status);

    List<TaskResponse> searchByTitle(String keyword);
}
