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

    List<Task> findByProjectId(String projectId);
    List<Task> findByAssigneeId(String assigneeId);

    Page<Task> findByProjectId(String projectId, Pageable pageable);
    Page<Task> findByProjectIdAndStatus(String projectId, TaskStatus status, Pageable pageable);
    Page<Task> findByAssigneeId(String assigneeId, Pageable pageable);
    Page<Task> findByAssigneeIdAndStatus(String assigneeId, TaskStatus status, Pageable pageable);
}
