package com.taskpulse.service;

import com.taskpulse.dto.CreateTaskRequest;
import com.taskpulse.dto.TaskListResponseDto;
import com.taskpulse.dto.TaskSummaryDto;
import com.taskpulse.dto.UpdateTaskRequest;
import com.taskpulse.exception.ResourceNotFoundException;
import com.taskpulse.model.Task;
import com.taskpulse.model.TaskPriority;
import com.taskpulse.model.TaskStatus;
import com.taskpulse.repository.TaskRepository;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Order;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class TaskService {

    private final TaskRepository taskRepository;

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @Transactional(readOnly = true)
    public TaskListResponseDto listTasks(
            Long userId,
            String statusStr,
            String priorityStr,
            String search,
            String sortBy,
            String sortOrder,
            int page,
            int limit
    ) {
        final TaskStatus statusFilter = (statusStr != null && !statusStr.trim().isEmpty())
                ? TaskStatus.fromValue(statusStr)
                : null;

        final TaskPriority priorityFilter = (priorityStr != null && !priorityStr.trim().isEmpty())
                ? TaskPriority.fromValue(priorityStr)
                : null;

        final boolean sortByPriority = "priority".equalsIgnoreCase(sortBy);
        final boolean ascending = "asc".equalsIgnoreCase(sortOrder);

        Specification<Task> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("userId"), userId));

            if (statusFilter != null) {
                predicates.add(cb.equal(root.get("status"), statusFilter));
            }
            if (priorityFilter != null) {
                predicates.add(cb.equal(root.get("priority"), priorityFilter));
            }
            if (search != null && !search.trim().isEmpty()) {
                String pattern = "%" + search.trim().toLowerCase() + "%";
                predicates.add(cb.like(cb.lower(root.get("title")), pattern));
            }

            // Sort priority by logical severity (LOW=1, MEDIUM=2, HIGH=3) rather than alphabetical enum text
            if (sortByPriority && query != null
                    && query.getResultType() != Long.class
                    && query.getResultType() != long.class) {
                Expression<Integer> weight = cb.<Integer>selectCase()
                        .when(cb.equal(root.get("priority"), TaskPriority.LOW), 1)
                        .when(cb.equal(root.get("priority"), TaskPriority.MEDIUM), 2)
                        .when(cb.equal(root.get("priority"), TaskPriority.HIGH), 3)
                        .otherwise(0);
                Order primaryOrder = ascending ? cb.asc(weight) : cb.desc(weight);
                Order secondaryOrder = cb.desc(root.get("createdAt"));
                query.orderBy(primaryOrder, secondaryOrder);
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        int safePage = Math.max(1, page);
        int safeLimit = Math.max(1, Math.min(100, limit));

        Pageable pageable;
        if (sortByPriority) {
            pageable = PageRequest.of(safePage - 1, safeLimit);
        } else {
            String sortProp = resolveSortProperty(sortBy);
            Sort.Direction direction = ascending ? Sort.Direction.ASC : Sort.Direction.DESC;
            pageable = PageRequest.of(safePage - 1, safeLimit, Sort.by(direction, sortProp));
        }

        Page<Task> taskPage = taskRepository.findAll(spec, pageable);

        TaskSummaryDto summary = new TaskSummaryDto(
                taskRepository.countByUserId(userId),
                taskRepository.countByUserIdAndStatus(userId, TaskStatus.TODO),
                taskRepository.countByUserIdAndStatus(userId, TaskStatus.IN_PROGRESS),
                taskRepository.countByUserIdAndStatus(userId, TaskStatus.DONE),
                taskRepository.countOverdueTasksByUserId(userId, LocalDate.now())
        );

        int totalPages = taskPage.getTotalPages() == 0 ? 1 : taskPage.getTotalPages();
        TaskListResponseDto.PaginationMetaDto paginationMeta = new TaskListResponseDto.PaginationMetaDto(
                safePage,
                safeLimit,
                taskPage.getTotalElements(),
                totalPages
        );

        return new TaskListResponseDto(taskPage.getContent(), paginationMeta, summary);
    }

    private String resolveSortProperty(String sortBy) {
        if ("due_date".equalsIgnoreCase(sortBy)) {
            return "dueDate";
        }
        if ("title".equalsIgnoreCase(sortBy)) {
            return "title";
        }
        return "createdAt";
    }

    @Transactional(readOnly = true)
    public Task getTaskById(Long userId, Long id) {
        return taskRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Task with id " + id + " was not found"));
    }

    @Transactional
    public Task createTask(Long userId, CreateTaskRequest request) {
        Task task = new Task(
                request.getTitle().trim(),
                request.getDescription() != null ? request.getDescription().trim() : "",
                request.getStatus(),
                request.getPriority(),
                request.getDueDate(),
                userId
        );
        return taskRepository.save(task);
    }

    @Transactional
    public Task updateTask(Long userId, Long id, UpdateTaskRequest request) {
        Task task = getTaskById(userId, id);

        if (request.getTitle() != null) {
            String trimmed = request.getTitle().trim();
            if (trimmed.isEmpty()) {
                throw new IllegalArgumentException("Title cannot be empty");
            }
            task.setTitle(trimmed);
        }

        if (request.getDescription() != null) {
            task.setDescription(request.getDescription().trim());
        }

        if (request.getStatus() != null) {
            task.setStatus(request.getStatus());
        }

        if (request.getPriority() != null) {
            task.setPriority(request.getPriority());
        }

        if (Boolean.TRUE.equals(request.getClearDueDate())) {
            task.setDueDate(null);
        } else if (request.getDueDate() != null) {
            task.setDueDate(request.getDueDate());
        }

        return taskRepository.save(task);
    }

    @Transactional
    public boolean deleteTask(Long userId, Long id) {
        Task task = getTaskById(userId, id);
        taskRepository.delete(task);
        return true;
    }
}
