package com.nhom3.ct240.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.nhom3.ct240.dto.notification.NotificationDTO;
import com.nhom3.ct240.service.NotificationService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
/**
 * Controller thông báo
 * - CN_27: Xem danh sách thông báo
 * - CN_28: Đánh dấu đã đọc
 */
@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    @Autowired
    private NotificationService notificationService;

    // CN_27: Lấy danh sách thông báo
    @GetMapping
    public List<NotificationDTO> getNotifications(
            @RequestParam String userId,
            @RequestParam(defaultValue = "false") boolean unreadOnly
    ) {
        return notificationService.getNotifications(userId, unreadOnly);
    }
    // CR-03: Danh sách thông báo có phân trang; GET /api/notifications cũ vẫn tương thích.
    @GetMapping("/page")
    public Page<NotificationDTO> getNotificationsPage(
            @RequestParam String userId,
            @RequestParam(defaultValue = "false") boolean unreadOnly,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 100);
        Pageable pageable = PageRequest.of(safePage, safeSize, Sort.by(Sort.Direction.DESC, "createdAt"));
        return notificationService.getNotificationsPage(userId, unreadOnly, pageable);
    }

    // CN_28: Đánh dấu 1 thông báo đã đọc
    @PatchMapping("/{id}/read")
    public void markAsRead(
            @PathVariable String id,
            @RequestParam String userId
    ) {
        notificationService.markAsRead(id, userId);
    }

    // CN_28: Đánh dấu tất cả đã đọc
    @PatchMapping("/read-all")
    public void markAllAsRead(
            @RequestParam String userId
    ) {
        notificationService.markAllAsRead(userId);
    }
}
