package com.nhom3.ct240.service;

import com.nhom3.ct240.dto.comment.CommentResponseDTO;
import com.nhom3.ct240.entity.Comment;
import com.nhom3.ct240.entity.Project;
import com.nhom3.ct240.entity.Task;
import com.nhom3.ct240.entity.User;
import com.nhom3.ct240.entity.enums.NotificationType;
import com.nhom3.ct240.entity.enums.Role;
import com.nhom3.ct240.repository.CommentRepository;
import com.nhom3.ct240.repository.ProjectRepository;
import com.nhom3.ct240.repository.TaskRepository;
import com.nhom3.ct240.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class CommentServiceImpl implements CommentService {

    private static final String DELETED_COMMENT_TEXT = "Bình luận đã bị xóa";

    @Autowired
    private CommentRepository commentRepository;
    @Autowired
    private ProjectRepository projectRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private NotificationService notificationService;
    @Autowired
    private TaskRepository taskRepository;

    @Override
    public CommentResponseDTO addComment(String taskId, String content, List<String> attachmentUrls,
                                         String currentUserId, String parentId) {
        if (content == null || content.trim().isEmpty()) {
            throw new IllegalArgumentException("Nội dung bình luận không được để trống!");
        }

        if (parentId != null && !parentId.isBlank()) {
            Comment parent = commentRepository.findById(parentId)
                    .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy bình luận cha!"));
            if (!taskId.equals(parent.getTaskId())) {
                throw new IllegalArgumentException("Bình luận cha không thuộc công việc này!");
            }
        }

        Comment comment = new Comment();
        comment.setTaskId(taskId);
        comment.setUserId(currentUserId);
        comment.setContent(content);
        comment.setAttachmentUrls(attachmentUrls == null ? new ArrayList<>() : attachmentUrls);
        comment.setParentId(parentId);
        comment.setIsDeleted(Boolean.FALSE);
        Comment savedComment = commentRepository.save(comment);

        Task task = taskRepository.findById(taskId).orElseThrow();
        User creator = userRepository.findById(currentUserId).orElseThrow();

        if (task.getAssigneeId() != null && !task.getAssigneeId().equals(currentUserId)) {
            notificationService.createNotification(
                    task.getAssigneeId(), creator.getFullName() + " đã bình luận trong [" + task.getTitle() + "]",
                    NotificationType.COMMENT_ADDED, task.getProjectId(), taskId);
        }

        if (content.contains("@")) {
            // Có thể mở rộng việc phân tích username được tag ở phiên bản sau.
        }

        if (content.toLowerCase().contains("lỗi") || content.toLowerCase().contains("block")) {
            Project project = projectRepository.findById(task.getProjectId()).orElseThrow();
            notificationService.createNotification(
                    project.getOwnerId(), "Chú ý: Task [" + task.getTitle() + "] có bình luận về lỗi/block",
                    NotificationType.COMMENT_ADDED, project.getId(), taskId);
        }

        return mapToResponseDTO(savedComment);
    }

    @Override
    public List<CommentResponseDTO> getCommentsByTask(String taskId) {
        // Không lọc các bản ghi đã xóa: phải giữ placeholder của bình luận cha để replies không mồ côi.
        return commentRepository.findByTaskIdOrderByCreatedAtAsc(taskId)
                .stream().map(this::mapToResponseDTO).toList();
    }

    @Override
    public CommentResponseDTO updateComment(String commentId, String newContent, String currentUserId) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy bình luận!"));

        if (Boolean.TRUE.equals(comment.getIsDeleted())) {
            throw new IllegalArgumentException("Không thể chỉnh sửa bình luận đã bị xóa!");
        }
        if (!comment.getUserId().equals(currentUserId)) {
            throw new AccessDeniedException("Bạn không có quyền sửa bình luận của người khác!");
        }
        if (newContent == null || newContent.trim().isEmpty()) {
            throw new IllegalArgumentException("Nội dung bình luận không được để trống!");
        }

        comment.setContent(newContent);
        comment.setUpdatedAt(LocalDateTime.now());
        comment.setEdited(true);
        return mapToResponseDTO(commentRepository.save(comment));
    }

    @Override
    public void deleteComment(String commentId, String currentUserId) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy bình luận!"));
        checkDeletePermission(comment, currentUserId);
        if (Boolean.TRUE.equals(comment.getIsDeleted())) {
            return; // DELETE có tính idempotent nhưng vẫn luôn kiểm tra quyền.
        }
        comment.setIsDeleted(Boolean.TRUE);
        comment.setUpdatedAt(LocalDateTime.now());
        commentRepository.save(comment); // Không xóa document để giữ parentId của replies.
    }

    private void checkDeletePermission(Comment comment, String currentUserId) {
        User actor = userRepository.findById(currentUserId)
                .orElseThrow(() -> new AccessDeniedException("Không xác định được người dùng."));
        if (actor.getRole() == Role.ADMIN || currentUserId.equals(comment.getUserId())) {
            return;
        }

        Task task = taskRepository.findById(comment.getTaskId())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy công việc của bình luận!"));
        Project project = projectRepository.findById(task.getProjectId())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy dự án của bình luận!"));
        boolean isProjectManager = actor.getId().equals(project.getOwnerId())
                || (actor.getRole() == Role.MANAGER
                && project.getManagerIds() != null && project.getManagerIds().contains(actor.getId()));
        if (!isProjectManager) {
            throw new AccessDeniedException("Bạn không có quyền xóa bình luận này!");
        }
    }

    private CommentResponseDTO mapToResponseDTO(Comment comment) {
        User author = userRepository.findById(comment.getUserId()).orElse(null);
        boolean isDeleted = Boolean.TRUE.equals(comment.getIsDeleted()); // null (document cũ) = false

        CommentResponseDTO dto = new CommentResponseDTO();
        dto.setId(comment.getId());
        dto.setTaskId(comment.getTaskId());
        dto.setParentId(comment.getParentId());
        dto.setContent(isDeleted ? DELETED_COMMENT_TEXT : comment.getContent());
        dto.setCreatedAt(comment.getCreatedAt());
        dto.setIsDeleted(isDeleted);
        dto.setAuthorId(comment.getUserId());
        dto.setAuthorName(author == null ? "Người dùng không xác định" : author.getFullName());
        dto.setAuthorAvatar(isDeleted || author == null ? null : author.getAvatarUrl());
        dto.setAttachmentUrls(isDeleted ? List.of() : comment.getAttachmentUrls());
        dto.setEdited(comment.isEdited());
        // Chỉ ánh xạ whitelist nêu trên; không serialize Entity User.
        return dto;
    }
}
