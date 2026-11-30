package com.nhom3.ct240.repository;

import com.nhom3.ct240.entity.Comment;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommentRepository extends MongoRepository<Comment, String> {

    /** Lấy cả bình luận thường lẫn bình luận đã xóa mềm để giữ nguyên cây replies. */
    List<Comment> findByTaskIdOrderByCreatedAtAsc(String taskId);

    List<Comment> findByTaskIdAndUserId(String taskId, String userId);
}
