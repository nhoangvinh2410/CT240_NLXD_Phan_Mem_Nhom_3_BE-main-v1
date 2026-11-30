package com.nhom3.ct240.controller;

import com.nhom3.ct240.entity.User;
import com.nhom3.ct240.service.ProjectService;
import com.nhom3.ct240.service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProjectControllerTest {

    @Mock
    private ProjectService projectService;

    @Mock
    private UserService userService;

    @Mock
    private UserDetails currentUser;

    @Test
    void removingProjectOwnerReturnsBadRequestWithBusinessMessage() {
        User admin = new User();
        admin.setId("admin-id");
        when(currentUser.getUsername()).thenReturn("admin");
        when(userService.findByUsername("admin")).thenReturn(Optional.of(admin));
        when(projectService.removeMember("project-id", "owner-id", "admin-id"))
                .thenThrow(new IllegalArgumentException("Không thể xóa chủ sở hữu khỏi dự án"));
        ProjectController controller = new ProjectController(projectService, userService);

        var response = controller.removeMember("project-id", "owner-id", currentUser);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Không thể xóa chủ sở hữu khỏi dự án", response.getBody());
    }
}
