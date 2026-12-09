package com.taskpulse;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.taskpulse.dto.CreateTaskRequest;
import com.taskpulse.dto.LoginRequest;
import com.taskpulse.dto.RegisterRequest;
import com.taskpulse.model.TaskPriority;
import com.taskpulse.model.TaskStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String registerAndGetToken(String name, String email, String password) throws Exception {
        RegisterRequest reg = new RegisterRequest();
        reg.setName(name);
        reg.setEmail(email);
        reg.setPassword(password);

        String body = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reg)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token", not(emptyOrNullString())))
                .andExpect(jsonPath("$.user.email", is(email.toLowerCase())))
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode node = objectMapper.readTree(body);
        return node.path("token").asText();
    }

    @Test
    void healthEndpointIsPublicAndProtectedEndpointsRequireAuth() throws Exception {
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("ok")));

        mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error.message", is("Authentication required")));
    }

    @Test
    void registerLoginAndStarterTasksFlow() throws Exception {
        String email = "alice-" + UUID.randomUUID() + "@example.com";
        String token = registerAndGetToken("Alice", email, "secret123");

        // Duplicate registration rejected
        RegisterRequest dup = new RegisterRequest();
        dup.setName("Alice Duplicate");
        dup.setEmail(email);
        dup.setPassword("secret123");
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dup)))
                .andExpect(status().isBadRequest());

        // Login succeeds
        LoginRequest login = new LoginRequest();
        login.setEmail(email);
        login.setPassword("secret123");
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(login)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token", not(emptyOrNullString())));

        // Wrong password returns 401
        login.setPassword("wrong-pass");
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(login)))
                .andExpect(status().isUnauthorized());

        // /api/auth/me returns current user
        mockMvc.perform(get("/api/auth/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user.name", is("Alice")));

        // Starter tasks seeded automatically
        mockMvc.perform(get("/api/tasks")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.summary.total", is(4)))
                .andExpect(jsonPath("$.pagination.total_items", is(4)));
    }

    @Test
    void crudLifecycleAndUserIsolation() throws Exception {
        String tokenA = registerAndGetToken("User A", "usera-" + UUID.randomUUID() + "@example.com", "pass1234");
        String tokenB = registerAndGetToken("User B", "userb-" + UUID.randomUUID() + "@example.com", "pass1234");

        CreateTaskRequest req = new CreateTaskRequest();
        req.setTitle("Deploy TaskPulse API");
        req.setDescription("Prepare Docker build and verify health check");
        req.setStatus(TaskStatus.TODO);
        req.setPriority(TaskPriority.HIGH);
        req.setDueDate(LocalDate.now().plusDays(3));

        String createdJson = mockMvc.perform(post("/api/tasks")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.task.title", is("Deploy TaskPulse API")))
                .andExpect(jsonPath("$.task.status", is("todo")))
                .andExpect(jsonPath("$.task.priority", is("high")))
                .andReturn()
                .getResponse()
                .getContentAsString();

        long taskId = objectMapper.readTree(createdJson).path("task").path("id").asLong();

        // Owner can retrieve, PUT update, and PATCH update
        mockMvc.perform(get("/api/tasks/" + taskId)
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.task.id", is((int) taskId)));

        mockMvc.perform(patch("/api/tasks/" + taskId)
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"in_progress\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.task.status", is("in_progress")));

        req.setTitle("Deploy TaskPulse API v2");
        req.setStatus(TaskStatus.DONE);
        req.setPriority(TaskPriority.LOW);
        req.setDueDate(null);
        mockMvc.perform(put("/api/tasks/" + taskId)
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.task.title", is("Deploy TaskPulse API v2")))
                .andExpect(jsonPath("$.task.status", is("done")))
                .andExpect(jsonPath("$.task.priority", is("low")));

        // Another user cannot view, update, or delete User A's task
        mockMvc.perform(get("/api/tasks/" + taskId)
                        .header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete("/api/tasks/" + taskId)
                        .header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isNotFound());

        // Owner deletes task
        mockMvc.perform(delete("/api/tasks/" + taskId)
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.deleted", is(true)));

        mockMvc.perform(get("/api/tasks/" + taskId)
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isNotFound());
    }

    @Test
    void filteringSearchingPrioritySortingPaginationAndValidation() throws Exception {
        String token = registerAndGetToken("Filter User", "filter-" + UUID.randomUUID() + "@example.com", "pass1234");

        // Search and filter
        mockMvc.perform(get("/api/tasks")
                        .header("Authorization", "Bearer " + token)
                        .param("search", "sprint")
                        .param("status", "in_progress")
                        .param("priority", "high"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tasks", hasSize(1)))
                .andExpect(jsonPath("$.tasks[0].title", containsString("sprint")));

        // Priority sorting (desc => high first, low last)
        mockMvc.perform(get("/api/tasks")
                        .header("Authorization", "Bearer " + token)
                        .param("sortBy", "priority")
                        .param("sortOrder", "desc")
                        .param("limit", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tasks[0].priority", is("high")))
                .andExpect(jsonPath("$.tasks[3].priority", is("low")));

        // Pagination check
        mockMvc.perform(get("/api/tasks")
                        .header("Authorization", "Bearer " + token)
                        .param("page", "1")
                        .param("limit", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tasks", hasSize(2)))
                .andExpect(jsonPath("$.pagination.page", is(1)))
                .andExpect(jsonPath("$.pagination.total_pages", is(2)));

        // Validation errors: blank title and invalid status
        mockMvc.perform(post("/api/tasks")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"\",\"status\":\"todo\",\"priority\":\"high\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.message", is("Validation failed")));

        mockMvc.perform(post("/api/tasks")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Bad enum\",\"status\":\"archived\",\"priority\":\"high\"}"))
                .andExpect(status().isBadRequest());
    }
}
