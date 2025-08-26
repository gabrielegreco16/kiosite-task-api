package com.kiosite.tasks.service.impl;

import com.kiosite.tasks.domain.Status;
import com.kiosite.tasks.domain.Task;
import com.kiosite.tasks.repository.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.data.domain.*;

import java.time.LocalDateTime;
import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class TaskServiceImplTest {

    @Mock
    private TaskRepository repository;

    @InjectMocks
    private TaskServiceImpl service;

    private final UUID taskId = UUID.randomUUID();

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void create_shouldPersistTaskWithDefaultStatus_whenStatusIsNull() {
        Task expected = Task.builder()
                .id(taskId)
                .title("New Task")
                .description("Some description")
                .status(Status.PENDING)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(repository.save(any(Task.class))).thenReturn(expected);

        Task result = service.create("New Task", "Some description", null);

        assertThat(result.getStatus()).isEqualTo(Status.PENDING);
        assertThat(result.getTitle()).isEqualTo("New Task");
        verify(repository).save(any(Task.class));
    }

    @Test
    void get_shouldReturnTask_whenIdExists() {
        Task task = Task.builder().id(taskId).title("Existing").status(Status.DONE).build();
        when(repository.findById(taskId)).thenReturn(Optional.of(task));

        Task result = service.get(taskId);

        assertThat(result).isEqualTo(task);
        verify(repository).findById(taskId);
    }

    @Test
    void get_shouldThrow_whenIdDoesNotExist() {
        when(repository.findById(taskId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.get(taskId))
                .isInstanceOf(NoSuchElementException.class)
                .hasMessageContaining("not found");

        verify(repository).findById(taskId);
    }

    @Test
    void update_shouldApplyChanges_whenValidTransition() {
        Task existing = Task.builder()
                .id(taskId)
                .title("Old")
                .description("Old desc")
                .status(Status.PENDING)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(repository.findById(taskId)).thenReturn(Optional.of(existing));
        when(repository.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));

        Task result = service.update(taskId, "Updated", "New desc", Status.IN_PROGRESS);

        assertThat(result.getTitle()).isEqualTo("Updated");
        assertThat(result.getDescription()).isEqualTo("New desc");
        assertThat(result.getStatus()).isEqualTo(Status.IN_PROGRESS);
        verify(repository).save(result);
    }

    @Test
    void update_shouldThrow_whenInvalidStatusTransition() {
        Task existing = Task.builder()
                .id(taskId)
                .status(Status.IN_PROGRESS)
                .build();

        when(repository.findById(taskId)).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> service.update(taskId, "Title", "Desc", Status.DONE))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("cannot be marked as DONE");

        verify(repository, never()).save(any());
    }

    @Test
    void delete_shouldRemoveTask_whenExists() {
        Task existing = Task.builder().id(taskId).build();
        when(repository.findById(taskId)).thenReturn(Optional.of(existing));

        service.delete(taskId);

        verify(repository).delete(existing);
    }

    @Test
    void list_shouldReturnFilteredTasks_whenStatusProvided() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Task> page = new PageImpl<>(List.of());
        when(repository.findAllByStatus(Status.DONE, pageable)).thenReturn(page);

        Page<Task> result = service.list(Status.DONE, pageable);

        assertThat(result.getContent()).isEmpty();
        verify(repository).findAllByStatus(Status.DONE, pageable);
    }

    @Test
    void list_shouldReturnAllTasks_whenStatusIsNull() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Task> page = new PageImpl<>(List.of());
        when(repository.findAll(pageable)).thenReturn(page);

        Page<Task> result = service.list(null, pageable);

        assertThat(result.getContent()).isEmpty();
        verify(repository).findAll(pageable);
    }
}
