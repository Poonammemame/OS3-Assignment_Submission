package com.taskpulse.controller;

import com.taskpulse.dto.CreateTaskRequest;
import com.taskpulse.dto.TaskListResponseDto;
import com.taskpulse.dto.UpdateTaskRequest;
import com.taskpulse.model.Task;
import com.taskpulse.model.User;
import com.taskpulse.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping
    public ResponseEntity<TaskListResponseDto> listTasks(
            @AuthenticationPrincipal User currentUser,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String priority,
            @RequestParam(required = false) String search,
            @RequestParam(required = false, defaultValue = "created_at") String sortBy,
            @RequestParam(required = false, defaultValue = "desc") String sortOrder,
            @RequestParam(required = false, defaultValue = "1") int page,
            @RequestParam(required = false, defaultValue = "8") int limit
    ) {
        TaskListResponseDto response = taskService.listTasks(
                currentUser.getId(), status, priority, search, sortBy, sortOrder, page, limit
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getTaskById(
            @AuthenticationPrincipal User currentUser,
            @PathVariable Long id
    ) {
        Task task = taskService.getTaskById(currentUser.getId(), id);
        return ResponseEntity.ok(Map.of("task", task));
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> createTask(
            @AuthenticationPrincipal User currentUser,
            @Valid @RequestBody CreateTaskRequest request
    ) {
        Task created = taskService.createTask(currentUser.getId(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("task", created));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateTaskFull(
            @AuthenticationPrincipal User currentUser,
            @PathVariable Long id,
            @Valid @RequestBody CreateTaskRequest request
    ) {
        UpdateTaskRequest updateReq = new UpdateTaskRequest();
        updateReq.setTitle(request.getTitle());
        updateReq.setDescription(request.getDescription());
        updateReq.setStatus(request.getStatus());
        updateReq.setPriority(request.getPriority());
        if (request.getDueDate() == null) {
            updateReq.setClearDueDate(true);
        } else {
            updateReq.setDueDate(request.getDueDate());
        }

        Task updated = taskService.updateTask(currentUser.getId(), id, updateReq);
        return ResponseEntity.ok(Map.of("task", updated));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateTaskPartial(
            @AuthenticationPrincipal User currentUser,
            @PathVariable Long id,
            @Valid @RequestBody UpdateTaskRequest request
    ) {
        Task updated = taskService.updateTask(currentUser.getId(), id, request);
        return ResponseEntity.ok(Map.of("task", updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteTask(
            @AuthenticationPrincipal User currentUser,
            @PathVariable Long id
    ) {
        taskService.deleteTask(currentUser.getId(), id);
        return ResponseEntity.ok(Map.of("deleted", true, "id", id));
    }
}
