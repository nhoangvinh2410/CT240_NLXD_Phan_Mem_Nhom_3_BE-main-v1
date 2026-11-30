package com.nhom3.ct240.service;

import com.nhom3.ct240.dto.user.UserUpdateDTO;
import com.nhom3.ct240.entity.User;
import com.nhom3.ct240.entity.enums.Role;
import com.nhom3.ct240.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private MongoTemplate mongoTemplate;

    @InjectMocks
    private UserService userService;

    @Test
    void updateUserCanDeactivateWithoutReplacingUnspecifiedPasswordOrRole() {
        User user = userWithAdminRole();
        UserUpdateDTO update = new UserUpdateDTO();
        update.setActive(false);
        when(userRepository.findById("user-id")).thenReturn(Optional.of(user));
        when(userRepository.save(user)).thenReturn(user);

        User updated = userService.updateUser("user-id", update);

        assertFalse(updated.isActive());
        assertEquals("existing-password", updated.getPassword());
        assertEquals(Role.ADMIN, updated.getRole());
        verify(passwordEncoder, never()).encode(org.mockito.ArgumentMatchers.anyString());
    }

    @Test
    void updateUserChangesPasswordAndRoleOnlyWhenProvided() {
        User user = userWithAdminRole();
        UserUpdateDTO update = new UserUpdateDTO();
        update.setPassword("new-password");
        update.setRole(Role.MANAGER);
        when(userRepository.findById("user-id")).thenReturn(Optional.of(user));
        when(passwordEncoder.encode("new-password")).thenReturn("encoded-password");
        when(userRepository.save(user)).thenReturn(user);

        User updated = userService.updateUser("user-id", update);

        assertEquals("encoded-password", updated.getPassword());
        assertEquals(Role.MANAGER, updated.getRole());
    }

    @Test
    void updateProfileIgnoresRoleAndDoesNotEncodeBlankPassword() {
        User user = userWithAdminRole();
        UserUpdateDTO update = new UserUpdateDTO();
        update.setPassword("  ");
        update.setRole(Role.MEMBER);
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(user));

        User updated = userService.updateProfile("admin", update);

        assertEquals("existing-password", updated.getPassword());
        assertEquals(Role.ADMIN, updated.getRole());
        verify(passwordEncoder, never()).encode(org.mockito.ArgumentMatchers.anyString());
        verify(userRepository, never()).save(user);
    }

    @Test
    void findUsersPageReturnsTotalMatchingRecordsAndOnlyRequestedPage() {
        User user = userWithAdminRole();
        when(mongoTemplate.count(any(Query.class), eq(User.class))).thenReturn(23L);
        when(mongoTemplate.find(any(Query.class), eq(User.class))).thenReturn(List.of(user));

        Page<User> result = userService.findUsersPage("admin", Role.ADMIN, PageRequest.of(1, 10));

        assertEquals(23, result.getTotalElements());
        assertEquals(1, result.getNumber());
        assertEquals(10, result.getSize());
        assertEquals(List.of(user), result.getContent());
    }

    private static User userWithAdminRole() {
        User user = new User();
        user.setId("user-id");
        user.setUsername("admin");
        user.setPassword("existing-password");
        user.setRole(Role.ADMIN);
        return user;
    }
}
