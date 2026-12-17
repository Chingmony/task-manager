package com.example.taskmanager.repository;

import com.example.taskmanager.entity.Task;
import com.example.taskmanager.entity.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

/**
 * No implementation needed: Spring Data generates it at startup.
 * JpaRepository already provides save, findById, findAll, deleteById, existsById...
 * The methods below are "derived queries": Spring builds the SQL from the method name.
 */
public interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findByStatus(TaskStatus status);

    // WHERE LOWER(title) LIKE LOWER('%keyword%')
    List<Task> findByTitleContainingIgnoreCase(String keyword);
}
