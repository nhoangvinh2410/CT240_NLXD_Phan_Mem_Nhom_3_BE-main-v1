package com.nhom3.ct240.entity;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Document(collection = "comments")
public class Comment {
    @Id
    private String id;
    private String taskId;
    private String userId;
    private String content;
    private String parentId;
    private List<String> attachmentUrls;
    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime updatedAt = LocalDateTime.now();
    private boolean edited = false;

    /**
     * Giá trị JSON/Java mới dùng tên isDeleted; ánh xạ xuống field "deleted"
     * hiện có trong MongoDB để không phải migrate các document cũ.
     * Document cũ thiếu field sẽ được service xử lý tương đương false.
     */
    @Field("deleted")
    private Boolean isDeleted = Boolean.FALSE;
}
