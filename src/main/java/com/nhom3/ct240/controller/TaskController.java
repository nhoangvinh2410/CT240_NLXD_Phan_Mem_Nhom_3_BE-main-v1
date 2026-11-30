package com.nhom3.ct240.controller;

import com.nhom3.ct240.dto.task.AssignTaskDTO;
import com.nhom3.ct240.dto.task.CreateTaskDTO;
import com.nhom3.ct240.dto.task.TaskUpdateDTO;
import com.nhom3.ct240.entity.Task;
import com.nhom3.ct240.entity.enums.TaskStatus;
import com.nhom3.ct240.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/tasks")
@CrossOrigin(origins = "*")
public class TaskController {

    private final TaskService taskService;

    @Autowired
    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    // CN_17: Tạo công việc mới
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<?> createTask(
            @Valid @RequestBody CreateTaskDTO createTaskDTO,
            Authentication authentication) {
        try {
            String username = authentication.getName();
            Task createdTask = taskService.createTask(createTaskDTO, username);
            return new ResponseEntity<>(createdTask, HttpStatus.CREATED);
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // CN_18: Chỉnh sửa công việc (CR-06: @Valid + @Version Optimistic Locking)
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<Task> updateTask(
            @PathVariable String id,
            @Valid @RequestBody TaskUpdateDTO updateDTO,
            Authentication authentication) {
        try {
            String username = authentication.getName();

            Task taskDetails = new Task();
            taskDetails.setTitle(updateDTO.getTitle());
            taskDetails.setDescription(updateDTO.getDescription());
            taskDetails.setStatus(TaskStatus.valueOf(updateDTO.getStatus()));
            taskDetails.setAssigneeId(updateDTO.getAssignedTo());
            taskDetails.setDeadline(updateDTO.getDeadline());
            taskDetails.setVersion(updateDTO.getVersion());

            Task updatedTask = taskService.updateTask(id, taskDetails, username);
            return ResponseEntity.ok(updatedTask);
        } catch (OptimisticLockingFailureException e) {
            // Ném tiếp để GlobalExceptionHandler trả về HTTP 409 Conflict
            throw e;
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // CN_19: Xóa công việc
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<Void> deleteTask(
            @PathVariable String id,
            Authentication authentication) {
        try {
            String username = authentication.getName();
            taskService.deleteTask(id, username);
            return ResponseEntity.noContent().build();
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // CN_21: Xem danh sách công việc
    @GetMapping
    public ResponseEntity<List<Task>> getAllTasks(
            @RequestParam(required = false) String projectId,
            @RequestParam(required = false) TaskStatus status,
            Authentication authentication) {
        try {
            String username = authentication.getName();
            if (projectId != null) {
                return ResponseEntity.ok(taskService.getTasksByProjectAndStatus(projectId, status, username));
            }
            return ResponseEntity.ok(taskService.findAllTasks());
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
    }

    /**
     * API phân trang dành cho danh sách dạng bảng. GET /api/tasks vẫn giữ
     * nguyên hành vi trả đầy đủ để không làm thiếu thẻ trên bảng Kanban.
     */
    @GetMapping("/page")
    public ResponseEntity<Page<Task>> getTasksPage(
            @RequestParam(required = false) String projectId,
            @RequestParam(required = false) TaskStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false) String sortOrder,
            Authentication authentication) {
        try {
            Page<Task> result = taskService.findTasksPage(projectId, status, page, size, sortBy, sortOrder,
                    authentication.getName());
            return ResponseEntity.ok(result);
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
    }

    // CN_22: Xem chi tiết công việc
    @GetMapping("/{id}")
    public ResponseEntity<Task> getTaskById(
            @PathVariable String id,
            Authentication authentication) {
        try {
            String username = authentication.getName();
            Optional<Task> task = taskService.findTaskById(id, username);
            return task.map(ResponseEntity::ok)
                    .orElseGet(() -> ResponseEntity.notFound().build());
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
    }

    // CN_20: Cập nhật trạng thái công việc
    @PatchMapping("/{id}/status")
    public ResponseEntity<Task> updateTaskStatus(
            @PathVariable String id,
            @RequestParam TaskStatus status,
            @RequestParam(required = false) String cancelReason,
            Authentication authentication) {
        try {
            String username = authentication.getName();
            Task updatedTask = taskService.updateTaskStatus(id, status, cancelReason, username);
            return ResponseEntity.ok(updatedTask);
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // CN_23: Phân công người thực hiện công việc
    @PatchMapping("/{id}/assign")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<Task> assignTask(
            @PathVariable String id,
            @RequestBody AssignTaskDTO assignTaskDTO,
            Authentication authentication) {
        try {
            String username = authentication.getName();
            Task updatedTask = taskService.assignTask(id, assignTaskDTO.getAssigneeId(), username);
            return ResponseEntity.ok(updatedTask);
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
}