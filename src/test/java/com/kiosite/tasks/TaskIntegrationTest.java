package com.kiosite.tasks;

import com.kiosite.tasks.domain.Status;
import com.kiosite.tasks.dto.CreateTaskRequest;
import com.kiosite.tasks.dto.TaskResponse;
import com.kiosite.tasks.dto.UpdateTaskRequest;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.*;

import java.util.*;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class TaskApiIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate rest;

    private String baseUrl;

    @BeforeEach
    void setup() {
        baseUrl = "http://localhost:" + port + "/tasks";
    }

    private HttpHeaders auth(String username, String password) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBasicAuth(username, password);
        return headers;
    }

    @Test
    void post_createTask_shouldReturn201_withAllFieldsValidated() {
        CreateTaskRequest request = new CreateTaskRequest("New Task", "desc", Status.PENDING);
        HttpEntity<CreateTaskRequest> entity = new HttpEntity<>(request, auth("user", "userpass"));

        ResponseEntity<TaskResponse> response = rest.postForEntity(baseUrl, entity, TaskResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        TaskResponse body = response.getBody();
        assertThat(body).isNotNull();
        assertThat(body.getId()).isNotNull();
        assertThat(body.getTitle()).isEqualTo("New Task");
        assertThat(body.getDescription()).isEqualTo("desc");
        assertThat(body.getStatus()).isEqualTo(Status.PENDING);
        assertThat(body.getCreatedAt()).isNotNull();
        assertThat(body.getUpdatedAt()).isNotNull();
    }

    @Test
    void get_taskById_shouldReturn200_withCorrectData() {
        CreateTaskRequest request = new CreateTaskRequest("Get Me", "desc", Status.PENDING);
        HttpEntity<CreateTaskRequest> entity = new HttpEntity<>(request, auth("user", "userpass"));
        TaskResponse created = rest.postForEntity(baseUrl, entity, TaskResponse.class).getBody();

        ResponseEntity<TaskResponse> response = rest.exchange(
                baseUrl + "/" + created.getId(),
                HttpMethod.GET,
                new HttpEntity<>(auth("user", "userpass")),
                TaskResponse.class
        );

        TaskResponse body = response.getBody();
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(body).isNotNull();
        assertThat(body.getId()).isEqualTo(created.getId());
        assertThat(body.getTitle()).isEqualTo("Get Me");
        assertThat(body.getDescription()).isEqualTo("desc");
        assertThat(body.getStatus()).isEqualTo(Status.PENDING);
        assertThat(body.getCreatedAt()).isNotNull();
        assertThat(body.getUpdatedAt()).isNotNull();
    }

    @Test
    void put_updateTask_shouldReturn200_withUpdatedFields() {
        CreateTaskRequest request = new CreateTaskRequest("To Update", "desc", Status.PENDING);
        HttpEntity<CreateTaskRequest> entity = new HttpEntity<>(request, auth("manager", "managerpass"));
        TaskResponse created = rest.postForEntity(baseUrl, entity, TaskResponse.class).getBody();

        UpdateTaskRequest update = new UpdateTaskRequest("Updated", "new desc", Status.IN_PROGRESS);
        HttpEntity<UpdateTaskRequest> updateEntity = new HttpEntity<>(update, auth("manager", "managerpass"));

        ResponseEntity<TaskResponse> response = rest.exchange(
                baseUrl + "/" + created.getId(),
                HttpMethod.PUT,
                updateEntity,
                TaskResponse.class
        );

        TaskResponse body = response.getBody();
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(body).isNotNull();
        assertThat(body.getId()).isEqualTo(created.getId());
        assertThat(body.getTitle()).isEqualTo("Updated");
        assertThat(body.getDescription()).isEqualTo("new desc");
        assertThat(body.getStatus()).isEqualTo(Status.IN_PROGRESS);
        assertThat(body.getUpdatedAt()).isNotNull();
    }

    @Test
    void delete_task_shouldReturn204_andRemoveResource() {
        CreateTaskRequest request = new CreateTaskRequest("To Delete", "desc", Status.PENDING);
        HttpEntity<CreateTaskRequest> entity = new HttpEntity<>(request, auth("admin", "adminpass"));
        TaskResponse created = rest.postForEntity(baseUrl, entity, TaskResponse.class).getBody();

        ResponseEntity<Void> response = rest.exchange(
                baseUrl + "/" + created.getId(),
                HttpMethod.DELETE,
                new HttpEntity<>(auth("admin", "adminpass")),
                Void.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);

        ResponseEntity<String> getAfterDelete = rest.exchange(
                baseUrl + "/" + created.getId(),
                HttpMethod.GET,
                new HttpEntity<>(auth("admin", "adminpass")),
                String.class
        );

        assertThat(getAfterDelete.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void get_listTasks_shouldReturnPageWithExpectedTask() {
        CreateTaskRequest request = new CreateTaskRequest("Paginated Task", "desc paginado", Status.PENDING);
        HttpEntity<CreateTaskRequest> entity = new HttpEntity<>(request, auth("user", "userpass"));
        TaskResponse created = rest.postForEntity(baseUrl, entity, TaskResponse.class).getBody();

        HttpEntity<Void> listEntity = new HttpEntity<>(auth("user", "userpass"));
        ResponseEntity<Map> response = rest.exchange(
                baseUrl + "?page=0&size=10&status=PENDING",
                HttpMethod.GET,
                listEntity,
                Map.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();

        List<Map<String, Object>> content = (List<Map<String, Object>>) response.getBody().get("content");
        assertThat(content).isNotEmpty();

        Optional<Map<String, Object>> match = content.stream()
                .filter(task -> task.get("id").equals(created.getId().toString()))
                .findFirst();

        assertThat(match).isPresent();
        Map<String, Object> task = match.get();

        assertThat(task.get("title")).isEqualTo("Paginated Task");
        assertThat(task.get("description")).isEqualTo("desc paginado");
        assertThat(task.get("status")).isEqualTo("PENDING");
        assertThat(task.get("createdAt")).isNotNull();
        assertThat(task.get("updatedAt")).isNotNull();
    }
}
