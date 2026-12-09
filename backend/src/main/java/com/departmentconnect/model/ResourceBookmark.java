package com.departmentconnect.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"userId", "resourceId"}))
public class ResourceBookmark {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private Long userId;
    private Long resourceId;
    private LocalDateTime savedAt = LocalDateTime.now();
    public ResourceBookmark() {}
    public ResourceBookmark(Long userId, Long resourceId) { this.userId=userId; this.resourceId=resourceId; }
    public Long getId(){return id;} public Long getUserId(){return userId;} public Long getResourceId(){return resourceId;}
    public LocalDateTime getSavedAt(){return savedAt;}
}
