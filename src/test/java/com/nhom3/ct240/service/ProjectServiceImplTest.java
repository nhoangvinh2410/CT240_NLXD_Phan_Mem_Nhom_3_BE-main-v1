package com.nhom3.ct240.service;

import com.nhom3.ct240.entity.Project;
import com.nhom3.ct240.entity.User;
import com.nhom3.ct240.entity.enums.Role;
import com.nhom3.ct240.repository.ProjectRepository;
import com.nhom3.ct240.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProjectServiceImplTest {

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private NotificationService notificationService;

    @Mock
    private ActivityLogService activityLogService;

    @InjectMocks
    private ProjectServiceImpl projectService;

    @BeforeEach
    void injectActivityLogService() {
        ReflectionTestUtils.setField(projectService, "activityLogService", activityLogService);
    }

    @Test
    void systemAdminCanRemoveMemberAndProjectParticipationIsSynchronized() {
        Project project = projectWithMember("member-id");
        User admin = userWithRole("admin-id", Role.ADMIN);
        User member = userWithRole("member-id", Role.MEMBER);
        member.setParticipatingProjectIds(new ArrayList<>(List.of("project-id", "other-project-id")));
        when(projectRepository.findById("project-id")).thenReturn(Optional.of(project));
        when(userRepository.findById("admin-id")).thenReturn(Optional.of(admin));
        when(userRepository.findById("member-id")).thenReturn(Optional.of(member));
        when(projectRepository.save(project)).thenReturn(project);

        Project updated = projectService.removeMember("project-id", "member-id", "admin-id");

        assertEquals(List.of(), updated.getMemberIds());
        assertEquals(List.of("other-project-id"), member.getParticipatingProjectIds());
        verify(userRepository).save(member);
        verify(projectRepository).save(project);
    }

    @Test
    void projectOwnerCannotBeRemovedEvenBySystemAdmin() {
        Project project = projectWithMember("owner-id");
        when(projectRepository.findById("project-id")).thenReturn(Optional.of(project));

        IllegalArgumentException error = assertThrows(
                IllegalArgumentException.class,
                () -> projectService.removeMember("project-id", "owner-id", "admin-id"));

        assertEquals("Không thể xóa chủ sở hữu khỏi dự án", error.getMessage());
    }

    @Test
    void unrelatedUserCannotRemoveProjectMember() {
        Project project = projectWithMember("member-id");
        User user = userWithRole("user-id", Role.MEMBER);
        when(projectRepository.findById("project-id")).thenReturn(Optional.of(project));
        when(userRepository.findById("user-id")).thenReturn(Optional.of(user));

        assertThrows(
                AccessDeniedException.class,
                () -> projectService.removeMember("project-id", "member-id", "user-id"));
    }

    private static Project projectWithMember(String memberId) {
        Project project = new Project();
        project.setId("project-id");
        project.setOwnerId("owner-id");
        project.setMemberIds(new ArrayList<>(List.of(memberId)));
        project.setManagerIds(new ArrayList<>());
        return project;
    }

    private static User userWithRole(String userId, Role role) {
        User user = new User();
        user.setId(userId);
        user.setRole(role);
        user.setFullName("Test user");
        return user;
    }
}
