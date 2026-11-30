package com.nhom3.ct240;

import com.nhom3.ct240.controller.NotificationController;
import com.nhom3.ct240.controller.UserController;
import com.nhom3.ct240.entity.User;
import com.nhom3.ct240.entity.enums.Role;
import com.nhom3.ct240.factory.TaskFactory;
import com.nhom3.ct240.repository.ProjectRepository;
import com.nhom3.ct240.repository.TaskRepository;
import com.nhom3.ct240.repository.UserRepository;
import com.nhom3.ct240.service.NotificationService;
import com.nhom3.ct240.service.TaskService;
import com.nhom3.ct240.service.UserService;
import com.nhom3.ct240.strategy.TaskStatusStrategyFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PaginationSizeLimitTest {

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

    @Mock
    private NotificationService notificationService;

    @Mock
    private UserService userService;

    private TaskService taskService;
    private NotificationController notificationController;
    private UserController userController;

    @BeforeEach
    void setUp() {
        taskService = new TaskService(
                taskRepository,
                projectRepository,
                userRepository,
                eventPublisher,
                taskFactory,
                statusStrategyFactory);
        notificationController = new NotificationController();
        ReflectionTestUtils.setField(notificationController, "notificationService", notificationService);
        userController = new UserController(userService);
    }

    @Test
    void taskPageClampsRequestedSizeToOneHundred() {
        User admin = new User();
        admin.setId("admin-id");
        admin.setRole(Role.ADMIN);
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(admin));
        when(taskRepository.findByProjectId(eq("project-id"), any(Pageable.class))).thenReturn(Page.empty());

        taskService.findTasksPage("project-id", null, 0, 500, "admin");

        ArgumentCaptor<Pageable> pageable = ArgumentCaptor.forClass(Pageable.class);
        verify(taskRepository).findByProjectId(eq("project-id"), pageable.capture());
        assertEquals(100, pageable.getValue().getPageSize());
    }

    @Test
    void notificationPageClampsRequestedSizeToOneHundred() {
        when(notificationService.getNotificationsPage(eq("user-id"), eq(false), any(Pageable.class)))
                .thenReturn(Page.empty());

        notificationController.getNotificationsPage("user-id", false, 0, 500);

        ArgumentCaptor<Pageable> pageable = ArgumentCaptor.forClass(Pageable.class);
        verify(notificationService).getNotificationsPage(eq("user-id"), eq(false), pageable.capture());
        assertEquals(100, pageable.getValue().getPageSize());
    }

    @Test
    void userPageClampsRequestedSizeToOneHundred() {
        when(userService.findUsersPage(isNull(), isNull(), any(Pageable.class))).thenReturn(Page.empty());

        userController.getUsersPage(0, 500, null, null, "fullName", "asc");

        ArgumentCaptor<Pageable> pageable = ArgumentCaptor.forClass(Pageable.class);
        verify(userService).findUsersPage(isNull(), isNull(), pageable.capture());
        assertEquals(100, pageable.getValue().getPageSize());
    }
}
