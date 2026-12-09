package com.taskpulse.repository;

import com.taskpulse.model.Task;
import com.taskpulse.model.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Optional;

public interface TaskRepository extends JpaRepository<Task, Long>, JpaSpecificationExecutor<Task> {

    Optional<Task> findByIdAndUserId(Long id, Long userId);

    long countByUserId(Long userId);

    long countByUserIdAndStatus(Long userId, TaskStatus status);

    @Query("SELECT COUNT(t) FROM Task t WHERE t.userId = :userId AND t.dueDate IS NOT NULL AND t.dueDate < :today AND t.status <> com.taskpulse.model.TaskStatus.DONE")
    long countOverdueTasksByUserId(@Param("userId") Long userId, @Param("today") LocalDate today);
}
