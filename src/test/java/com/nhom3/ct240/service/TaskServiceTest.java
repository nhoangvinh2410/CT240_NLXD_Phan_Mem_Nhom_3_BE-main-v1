package com.nhom3.ct240.service;

import com.nhom3.ct240.entity.Task;
import com.nhom3.ct240.entity.User;
import com.nhom3.ct240.entity.enums.Role;
import com.nhom3.ct240.entity.enums.TaskStatus;
import com.nhom3.ct240.event.TaskUpdatedEvent;
import com.nhom3.ct240.factory.TaskFactory;
import com.nhom3.ct240.repository.ProjectRepository;
import com.nhom3.ct240.repository.TaskRepository;
import com.nhom3.ct240.repository.UserRepository;
import com.nhom3.ct240.strategy.TaskStatusStrategyFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    @Mock
    private TaskFactory taskFactory;

    @Mock
    private TaskStatusStrategyFactory statusStrategyFactory;

    @InjectMocks
    private TaskService taskService;

    @Test
    void updateTaskPersistsRequestedStatus() {
        Task existingTask = new Task();
        existingTask.setId("task-id");
        existingTask.setProjectId("project-id");
        existingTask.setVersion(1L);
        existingTask.setStatus(TaskStatus.TO_DO);

        Task taskDetails = new Task();
        taskDetails.setVersion(1L);
        taskDetails.setStatus(TaskStatus.DONE);

        User editor = new User();
        editor.setId("admin-id");
        editor.setRole(Role.ADMIN);

        when(taskRepository.findById("task-id")).thenReturn(Optional.of(existingTask));
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(editor));
        when(taskRepository.save(existingTask)).thenReturn(existingTask);

        Task updatedTask = taskService.updateTask("task-id", taskDetails, "admin");

        assertEquals(TaskStatus.DONE, updatedTask.getStatus());
        verify(taskRepository).save(existingTask);
        verify(eventPublisher).publishEvent(org.mockito.ArgumentMatchers.any(TaskUpdatedEvent.class));
    }
}
