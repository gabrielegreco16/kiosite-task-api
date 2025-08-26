package com.kiosite.tasks.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kiosite.tasks.config.SecurityConfig;
import com.kiosite.tasks.domain.Status;
import com.kiosite.tasks.domain.Task;
import com.kiosite.tasks.dto.CreateTaskRequest;
import com.kiosite.tasks.dto.UpdateTaskRequest;
import com.kiosite.tasks.service.TaskService;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.NoSuchElementException;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TaskController.class)
@Import(SecurityConfig.class)
class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TaskService service;

    @Autowired
    private ObjectMapper objectMapper;

    private final UUID taskId = UUID.randomUUID();

    @Test
    @WithMockUser(authorities = "ROLE_USER")
    void create_shouldReturn201_whenValidRequest() throws Exception {
        CreateTaskRequest request = new CreateTaskRequest("Task title", "desc", Status.PENDING);
        Task created = Task.builder().id(taskId).title("Task title").status(Status.PENDING).build();

        when(service.create(anyString(), anyString(), any())).thenReturn(created);

        mockMvc.perform(post("/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/tasks/" + taskId))
                .andExpect(jsonPath("$.id").value(taskId.toString()))
                .andExpect(jsonPath("$.title").value("Task title"));
    }

    @Test
    @WithMockUser(authorities = "ROLE_USER")
    void create_shouldReturn400_whenTitleIsBlank() throws Exception {
        CreateTaskRequest request = new CreateTaskRequest(" ", "desc", Status.PENDING);

        mockMvc.perform(post("/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Validation Failed"));
    }

    @Test
    @WithMockUser(authorities = "ROLE_MANAGER")
    void update_shouldReturn200_whenValid() throws Exception {
        UpdateTaskRequest request = new UpdateTaskRequest("Updated", "desc", Status.IN_PROGRESS);
        Task updated = Task.builder().id(taskId).title("Updated").status(Status.IN_PROGRESS).build();

        when(service.update(eq(taskId), anyString(), anyString(), any())).thenReturn(updated);

        mockMvc.perform(put("/tasks/" + taskId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated"))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));
    }

    @Test
    @WithMockUser(authorities = "ROLE_MANAGER")
    void update_shouldReturn400_whenBusinessRuleFails() throws Exception {
        UpdateTaskRequest request = new UpdateTaskRequest("Title", "desc", Status.DONE);

        doThrow(new IllegalStateException("A task cannot be marked as DONE if it's still IN_PROGRESS."))
                .when(service).update(eq(taskId), anyString(), anyString(), eq(Status.DONE));

        mockMvc.perform(put("/tasks/" + taskId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("A task cannot be marked as DONE if it's still IN_PROGRESS."));
    }

    @Test
    @WithMockUser(authorities = "ROLE_ADMIN")
    void delete_shouldReturn204_whenSuccessful() throws Exception {
        doNothing().when(service).delete(taskId);

        mockMvc.perform(delete("/tasks/" + taskId))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser(authorities = "ROLE_USER")
    void get_shouldReturn404_whenNotFound() throws Exception {
        when(service.get(taskId)).thenThrow(new NoSuchElementException("Task with ID " + taskId + " not found"));

        mockMvc.perform(get("/tasks/" + taskId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Task with ID " + taskId + " not found"));
    }
}
