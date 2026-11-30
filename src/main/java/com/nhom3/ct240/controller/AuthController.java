package com.nhom3.ct240.controller;

import com.nhom3.ct240.dto.auth.AuthResponse;
import com.nhom3.ct240.dto.auth.LoginRequest;
import com.nhom3.ct240.dto.auth.RegisterRequest;
import com.nhom3.ct240.dto.user.UserResponseDTO;
import com.nhom3.ct240.entity.User;
import com.nhom3.ct240.exception.AccountLockedException;
import com.nhom3.ct240.service.UserService;
import com.nhom3.ct240.util.JwtUtil;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Controller xử lý xác thực: đăng ký, đăng nhập, lấy thông tin user hiện tại
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final int MAX_FAILED_ATTEMPTS = 5;
    private static final int LOCK_DURATION_MINUTES = 15;

    private final UserService userService;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;

    public AuthController(UserService userService, JwtUtil jwtUtil, PasswordEncoder passwordEncoder) {
        this.userService = userService;
        this.jwtUtil = jwtUtil;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        try {
            User registeredUser = userService.register(
                    request.getUsername(),
                    request.getEmail(),
                    request.getPassword(),
                    request.getFullName()
            );

            // Load UserDetails để tạo token
            UserDetails userDetails = userService.loadUserByUsername(registeredUser.getUsername());
            String token = jwtUtil.generateToken(userDetails);

            // Chỉ trả về các trường cần thiết, không có password
            UserResponseDTO userResponse = new UserResponseDTO(
                    registeredUser.getId(),
                    registeredUser.getUsername(),
                    registeredUser.getEmail(),
                    registeredUser.getFullName(),
                    registeredUser.getAvatarUrl(),
                    registeredUser.getRole(),
                    registeredUser.isEnabled()
            );

            AuthResponse response = new AuthResponse(token, "Đăng ký thành công", userResponse);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new AuthResponse(null, e.getMessage(), null));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new AuthResponse(null, "Lỗi server: " + e.getMessage(), null));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        User user = userService.findByUsername(request.getUsername()).orElse(null);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
                    "message", "Tên đăng nhập hoặc mật khẩu không chính xác."
            ));
        }

        if (Boolean.FALSE.equals(user.isActive())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
                    "status", HttpStatus.UNAUTHORIZED.value(),
                    "code", "ACCOUNT_LOCKED",
                    "message", "Tài khoản của bạn đã bị khóa hoặc ngừng hoạt động."
            ));
        }

        LocalDateTime now = LocalDateTime.now();
        if (user.getLockUntil() != null && user.getLockUntil().isAfter(now)) {
            Duration remaining = Duration.between(now, user.getLockUntil());
            throw new AccountLockedException(
                    user.getLockUntil(),
                    remaining.toMinutes(),
                    remaining.getSeconds() % 60
            );
        }
        if (user.getLockUntil() != null) {
            user.setFailedLoginAttempts(0);
            user.setLockUntil(null);
            userService.saveUser(user);
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            int failedAttempts = (user.getFailedLoginAttempts() == null ? 0 : user.getFailedLoginAttempts()) + 1;
            user.setFailedLoginAttempts(failedAttempts);

            if (failedAttempts >= MAX_FAILED_ATTEMPTS) {
                LocalDateTime lockUntil = LocalDateTime.now().plusMinutes(LOCK_DURATION_MINUTES);
                user.setLockUntil(lockUntil);
                userService.saveUser(user);
                throw new AccountLockedException(lockUntil, LOCK_DURATION_MINUTES, 0);
            }

            userService.saveUser(user);
            int remainingAttempts = MAX_FAILED_ATTEMPTS - failedAttempts;
            Map<String, Object> body = new HashMap<>();
            body.put("message", "Sai tên đăng nhập hoặc mật khẩu. Bạn còn " + remainingAttempts
                    + " lần thử trước khi tài khoản bị tạm khóa 15 phút.");
            body.put("remainingAttempts", remainingAttempts);
            body.put("failedLoginAttempts", failedAttempts);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(body);
        }

        user.setFailedLoginAttempts(0);
        user.setLockUntil(null);
        user = userService.saveUser(user);

        UserDetails userDetails = user;
        String token = jwtUtil.generateToken(userDetails);
        UserResponseDTO userResponse = new UserResponseDTO(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getFullName(),
                user.getAvatarUrl(),
                user.getRole(),
                user.isEnabled()
        );

        AuthResponse response = new AuthResponse(token, "Đăng nhập thành công", userResponse);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponseDTO> getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        String username = auth.getName();
        User user = userService.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        UserResponseDTO userResponse = new UserResponseDTO(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getFullName(),
                user.getAvatarUrl(),
                user.getRole(),
                user.isEnabled()
        );

        return ResponseEntity.ok(userResponse);
    }
}
