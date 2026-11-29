package com.nhom3.ct240.service;

import com.nhom3.ct240.dto.comment.CommentResponseDTO;

import java.util.List;

public interface CommentService {

    CommentResponseDTO addComment(String taskId, String content, List<String> attachmentUrls,
                                  String currentUserId, String parentId);

    List<CommentResponseDTO> getCommentsByTask(String taskId);

    CommentResponseDTO updateComment(String commentId, String newContent, String currentUserId);

    void deleteComment(String commentId, String currentUserId);
}
