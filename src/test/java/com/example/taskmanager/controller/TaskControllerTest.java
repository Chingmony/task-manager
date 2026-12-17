package com.example.taskmanager.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.example.taskmanager.dto.TaskRequest;
import com.example.taskmanager.dto.TaskResponse;
import com.example.taskmanager.entity.TaskPriority;
import com.example.taskmanager.entity.TaskStatus;
import com.example.taskmanager.exception.ResourceNotFoundException;
import com.example.taskmanager.service.TaskService;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

// Loads only the web layer (controller + exception handler + JSON); the service is mocked.
@WebMvcTest(TaskController.class)
class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private TaskService taskService;

    private TaskResponse response(Long id) {
        LocalDateTime now = LocalDateTime.now();
        return new TaskResponse(id, "Learn Spring", "Boot basics",
                TaskStatus.TODO, TaskPriority.MEDIUM, now, now);
    }

    private String json(Object o) throws Exception {
        return objectMapper.writeValueAsString(o);
    }

    @Test
    void createTask_validInput_returns201() throws Exception {
        TaskRequest request = new TaskRequest("Learn Spring", "Boot basics",
                TaskStatus.TODO, TaskPriority.MEDIUM);
        when(taskService.create(any(TaskRequest.class))).thenReturn(response(1L));

        mockMvc.perform(post("/api/tasks").contentType(MediaType.APPLICATION_JSON).content(json(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Learn Spring"));
    }

    @Test
    void createTask_blankTitle_returns400WithFieldError() throws Exception {
        TaskRequest invalid = new TaskRequest("  ", null, TaskStatus.TODO, TaskPriority.LOW);

        mockMvc.perform(post("/api/tasks").contentType(MediaType.APPLICATION_JSON).content(json(invalid)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.title").exists());
    }

    @Test
    void createTask_missingStatus_returns400() throws Exception {
        String body = "{\"title\":\"x\",\"priority\":\"LOW\"}";

        mockMvc.perform(post("/api/tasks").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.status").exists());
    }

    @Test
    void createTask_unknownEnumValue_returns400() throws Exception {
        String body = "{\"title\":\"x\",\"status\":\"DONE\",\"priority\":\"LOW\"}";

        mockMvc.perform(post("/api/tasks").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getAll_returnsList() throws Exception {
        when(taskService.getAll()).thenReturn(List.of(response(1L), response(2L)));

        mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void getById_existing_returns200() throws Exception {
        when(taskService.getById(1L)).thenReturn(response(1L));

        mockMvc.perform(get("/api/tasks/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void getById_missing_returns404() throws Exception {
        when(taskService.getById(99L)).thenThrow(new ResourceNotFoundException("Task not found with id 99"));

        mockMvc.perform(get("/api/tasks/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Task not found with id 99"));
    }

    @Test
    void getById_nonNumericId_returns400() throws Exception {
        mockMvc.perform(get("/api/tasks/abc")).andExpect(status().isBadRequest());
    }

    @Test
    void update_validInput_returns200() throws Exception {
        TaskRequest request = new TaskRequest("Updated", "d", TaskStatus.COMPLETED, TaskPriority.HIGH);
        when(taskService.update(eq(1L), any(TaskRequest.class))).thenReturn(response(1L));

        mockMvc.perform(put("/api/tasks/1").contentType(MediaType.APPLICATION_JSON).content(json(request)))
                .andExpect(status().isOk());
    }

    @Test
    void update_missing_returns404() throws Exception {
        TaskRequest request = new TaskRequest("Updated", "d", TaskStatus.COMPLETED, TaskPriority.HIGH);
        when(taskService.update(eq(9L), any(TaskRequest.class)))
                .thenThrow(new ResourceNotFoundException("Task not found with id 9"));

        mockMvc.perform(put("/api/tasks/9").contentType(MediaType.APPLICATION_JSON).content(json(request)))
                .andExpect(status().isNotFound());
    }

    @Test
    void delete_existing_returns204() throws Exception {
        mockMvc.perform(delete("/api/tasks/1")).andExpect(status().isNoContent());
        verify(taskService).delete(1L);
    }

    @Test
    void delete_missing_returns404() throws Exception {
        doThrow(new ResourceNotFoundException("Task not found with id 9")).when(taskService).delete(9L);

        mockMvc.perform(delete("/api/tasks/9")).andExpect(status().isNotFound());
    }

    @Test
    void getByStatus_returnsFilteredList() throws Exception {
        when(taskService.getByStatus(TaskStatus.TODO)).thenReturn(List.of(response(1L)));

        mockMvc.perform(get("/api/tasks/status/TODO"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void getByStatus_invalidStatus_returns400() throws Exception {
        mockMvc.perform(get("/api/tasks/status/DONE")).andExpect(status().isBadRequest());
    }

    @Test
    void search_returnsMatches() throws Exception {
        when(taskService.searchByTitle("spring")).thenReturn(List.of(response(1L)));

        mockMvc.perform(get("/api/tasks/search").param("title", "spring"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Learn Spring"));
    }
}
