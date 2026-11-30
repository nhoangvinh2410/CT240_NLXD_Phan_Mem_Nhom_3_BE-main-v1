package com.nhom3.ct240.repository;

import com.nhom3.ct240.entity.Task;
import com.nhom3.ct240.entity.enums.TaskStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskRepository extends MongoRepository<Task, String> {

    /**
     * Tìm tất cả các công việc thuộc về một dự án cụ thể.
     * @param projectId ID của dự án
     * @return Danh sách các công việc
     */
    List<Task> findByProjectId(String projectId);

    /**
     * Tìm tất cả các công việc được giao cho một người dùng cụ thể.
     * @param assigneeId ID của người được giao
     * @return Danh sách các công việc
     */
    List<Task> findByAssigneeId(String assigneeId);

    // CR-03: Truy vấn phân trang
    Page<Task> findByProjectId(String projectId, Pageable pageable);
    Page<Task> findByProjectIdAndStatus(String projectId, TaskStatus status, Pageable pageable);
    Page<Task> findByAssigneeId(String assigneeId, Pageable pageable);
    Page<Task> findByAssigneeIdAndStatus(String assigneeId, TaskStatus status, Pageable pageable);
}
