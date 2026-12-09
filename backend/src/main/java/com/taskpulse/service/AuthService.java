package com.taskpulse.service;

import com.taskpulse.dto.AuthResponse;
import com.taskpulse.dto.LoginRequest;
import com.taskpulse.dto.RegisterRequest;
import com.taskpulse.model.Task;
import com.taskpulse.model.TaskPriority;
import com.taskpulse.model.TaskStatus;
import com.taskpulse.model.User;
import com.taskpulse.repository.TaskRepository;
import com.taskpulse.repository.UserRepository;
import com.taskpulse.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final TaskRepository taskRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UserRepository userRepository,
            TaskRepository taskRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService
    ) {
        this.userRepository = userRepository;
        this.taskRepository = taskRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new IllegalArgumentException("An account with this email already exists");
        }

        User user = new User(
                request.getName().trim(),
                normalizedEmail,
                passwordEncoder.encode(request.getPassword())
        );
        user = userRepository.save(user);

        seedStarterTasks(user.getId());

        String token = jwtService.generateToken(user.getId(), user.getEmail());
        return new AuthResponse(token, user);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();
        User user = userRepository.findByEmailIgnoreCase(normalizedEmail)
                .orElseThrow(() -> new SecurityException("Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new SecurityException("Invalid email or password");
        }

        String token = jwtService.generateToken(user.getId(), user.getEmail());
        return new AuthResponse(token, user);
    }

    private void seedStarterTasks(Long userId) {
        LocalDate today = LocalDate.now();
        List<Task> starters = List.of(
                new Task(
                        "Review sprint deliverables",
                        "Verify API contracts, input validation, and responsive dashboard behavior.",
                        TaskStatus.IN_PROGRESS,
                        TaskPriority.HIGH,
                        today.plusDays(1),
                        userId
                ),
                new Task(
                        "Prepare project README & screenshots",
                        "Document STS backend setup, Eclipse frontend setup, database schema, and sample workflows.",
                        TaskStatus.TODO,
                        TaskPriority.MEDIUM,
                        today.plusDays(2),
                        userId
                ),
                new Task(
                        "Audit overdue task indicator",
                        "Ensure incomplete tasks with past due dates are clearly highlighted on the board.",
                        TaskStatus.TODO,
                        TaskPriority.HIGH,
                        today.minusDays(1),
                        userId
                ),
                new Task(
                        "Verify database persistence across restarts",
                        "Confirm created and updated tasks remain saved after restarting the Spring Boot server.",
                        TaskStatus.DONE,
                        TaskPriority.LOW,
                        today.minusDays(2),
                        userId
                )
        );
        taskRepository.saveAll(starters);
    }
}
