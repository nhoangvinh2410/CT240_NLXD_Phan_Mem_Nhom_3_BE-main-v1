package com.nhom3.ct240.dto.comment;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO phản hồi an toàn cho API bình luận.
 * Không đưa đối tượng User/Entity vào JSON để tránh lộ email, phone, password.
 */
@Data
public class CommentResponseDTO {
    private String id;
    private String taskId;
    private String parentId;
    private String content;
    private LocalDateTime createdAt;
    private Boolean isDeleted;
    private String authorId;
    private String authorName;
    private String authorAvatar;

    // Các trường hiển thị công khai, không chứa thông tin định danh nhạy cảm.
    private List<String> attachmentUrls;
    private Boolean edited;
}
