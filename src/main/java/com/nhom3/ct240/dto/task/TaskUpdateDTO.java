package com.nhom3.ct240.dto.task;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

/**
 * Data Transfer Object (DTO) phục vụ cập nhật thông tin công việc (Task).
 * Thuộc yêu cầu bảo trì CR-06:
 * - TC04: Kiểm tra ràng buộc dữ liệu đầu vào (Validation)
 * - TC03: Truyền kèm phiên bản dữ liệu (version) để chống ghi đè đồng thời (Optimistic Locking)
 * 
 * @author Nguyễn Quang Huy (B2404987)
 */
public class TaskUpdateDTO {

    // TC04: Kiểm tra tiêu đề không được rỗng/khoảng trắng và tối đa 200 ký tự
    @NotBlank(message = "Tiêu đề công việc không được để trống hoặc chỉ chứa khoảng trắng")
    @Size(max = 200, message = "Tiêu đề công việc không được vượt quá 200 ký tự")
    private String title;

    // Mô tả công việc không vượt quá 2000 ký tự
    @Size(max = 2000, message = "Mô tả công việc không được vượt quá 2000 ký tự")
    private String description;

    // TC04: Trạng thái công việc không được để trống
    @NotBlank(message = "Trạng thái công việc không được để trống")
    private String status;

    // Người thực hiện công việc (tùy chọn)
    private String assignedTo;

    // Hạn chót hoàn thành công việc (tùy chọn)
    private LocalDateTime deadline;

    // TC03: Bắt buộc gửi kèm phiên bản version hiện tại từ Frontend để so khớp khi lưu
    @NotNull(message = "Phiên bản dữ liệu (version) là bắt buộc để chống ghi đè dữ liệu đồng thời")
    private Long version;

    // Constructor mặc định (cần thiết cho Jackson Serializer)
    public TaskUpdateDTO() {}

    // Constructor đầy đủ tham số
    public TaskUpdateDTO(String title, String description, String status, String assignedTo, LocalDateTime deadline, Long version) {
        this.title = title;
        this.description = description;
        this.status = status;
        this.assignedTo = assignedTo;
        this.deadline = deadline;
        this.version = version;
    }

    // ==================== GETTERS & SETTERS ====================

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getAssignedTo() {
        return assignedTo;
    }

    public void setAssignedTo(String assignedTo) {
        this.assignedTo = assignedTo;
    }

    public LocalDateTime getDeadline() {
        return deadline;
    }

    public void setDeadline(LocalDateTime deadline) {
        this.deadline = deadline;
    }

    public Long getVersion() {
        return version;
    }

    public void setVersion(Long version) {
        this.version = version;
    }
}