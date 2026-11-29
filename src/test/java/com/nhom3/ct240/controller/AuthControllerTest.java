package com.nhom3.ct240.controller;

import com.nhom3.ct240.dto.auth.LoginRequest;
import com.nhom3.ct240.entity.User;
import com.nhom3.ct240.exception.AccountLockedException;
import com.nhom3.ct240.exception.GlobalExceptionHandler;
import com.nhom3.ct240.service.UserService;
import com.nhom3.ct240.util.JwtUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private UserService userService;

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthController authController;

    @Test
    void inactiveAccountKeepsPermanentLockResponseBeforeTemporaryLockCheck() {
        User user = userWithPassword();
        user.setActive(false);
        user.setLockUntil(LocalDateTime.now().plusMinutes(15));
        when(userService.findByUsername("alice")).thenReturn(Optional.of(user));

        ResponseEntity<?> response = authController.login(loginRequest());

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertEquals("ACCOUNT_LOCKED", ((Map<?, ?>) response.getBody()).get("code"));
        verify(passwordEncoder, never()).matches(any(), any());
    }

    @Test
    void incorrectPasswordPersistsAttemptsAndReturnsRemainingAttempts() {
        User user = userWithPassword();
        when(userService.findByUsername("alice")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("incorrect", "encoded-password")).thenReturn(false);
        when(userService.saveUser(user)).thenReturn(user);

        ResponseEntity<?> response = authController.login(loginRequest());
        Map<?, ?> body = (Map<?, ?>) response.getBody();

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertEquals(1, body.get("failedLoginAttempts"));
        assertEquals(4, body.get("remainingAttempts"));
        assertEquals(1, user.getFailedLoginAttempts());
        verify(userService).saveUser(user);
    }

    @Test
    void fifthIncorrectPasswordLocksAccountAndThrowsLockedException() {
        User user = userWithPassword();
        user.setFailedLoginAttempts(4);
        when(userService.findByUsername("alice")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("incorrect", "encoded-password")).thenReturn(false);
        when(userService.saveUser(user)).thenReturn(user);

        AccountLockedException exception = assertThrows(
                AccountLockedException.class,
                () -> authController.login(loginRequest())
        );

        assertEquals(15, exception.getRemainingMinutes());
        assertEquals(0, exception.getRemainingSeconds());
        assertEquals(5, user.getFailedLoginAttempts());
        verify(userService).saveUser(user);
    }

    @Test
    void activeTemporaryLockIsCheckedBeforePasswordMatching() {
        User user = userWithPassword();
        LocalDateTime lockUntil = LocalDateTime.now().plusMinutes(10);
        user.setLockUntil(lockUntil);
        when(userService.findByUsername("alice")).thenReturn(Optional.of(user));

        assertThrows(AccountLockedException.class, () -> authController.login(loginRequest()));

        verify(passwordEncoder, never()).matches(any(), any());
    }

    @Test
    void temporaryLockHandlerReturnsStandard423Payload() {
        LocalDateTime lockUntil = LocalDateTime.now().plusMinutes(15);
        AccountLockedException exception = new AccountLockedException(lockUntil, 14, 59);

        ResponseEntity<Map<String, Object>> response =
                new GlobalExceptionHandler().handleAccountLocked(exception);

        assertEquals(HttpStatus.LOCKED, response.getStatusCode());
        assertEquals(423, response.getBody().get("status"));
        assertEquals("ACCOUNT_TEMP_LOCKED", response.getBody().get("code"));
        assertEquals(14L, response.getBody().get("remainingMinutes"));
        assertEquals(59L, response.getBody().get("remainingSeconds"));
        assertEquals(lockUntil, response.getBody().get("lockUntil"));
    }

    private static User userWithPassword() {
        User user = new User();
        user.setUsername("alice");
        user.setPassword("encoded-password");
        return user;
    }

    private static LoginRequest loginRequest() {
        LoginRequest request = new LoginRequest();
        request.setUsername("alice");
        request.setPassword("incorrect");
        return request;
    }
}
