package com.nhom3.ct240.entity;

import org.springframework.data.annotation.Version;
import com.nhom3.ct240.entity.enums.TaskPriority;
import com.nhom3.ct240.entity.enums.TaskStatus;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Data
@Document(collection = "tasks")
@CompoundIndex(name = "idx_task_project_status_deadline", def = "{'projectId': 1, 'status': 1, 'deadline': 1}")
public class Task {
    @Id
    private String id;
    private String projectId;
    private String title;
    private String description;
    private String assigneeId;
    private LocalDateTime deadline;
    private TaskPriority priority = TaskPriority.MEDIUM;
    private TaskStatus status = TaskStatus.TO_DO;
    private String cancelReason;
    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime updatedAt = LocalDateTime.now();

    @Version
    private Long version;

    public Long getVersion() { return version; }
    public void setVersion(Long version) { this.version = version; }
}
