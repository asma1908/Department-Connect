package com.departmentconnect.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class StudyResource {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String title;
    private String subject;
    private String type;
    private String fileName;
    private String uploadedBy;
    private String departmentCode;
    private String status = "PENDING";
    private long downloadCount = 0;
    private LocalDateTime uploadedAt;

    public StudyResource() {}
    public StudyResource(String title, String subject, String type, String fileName, String uploadedBy, String departmentCode) {
        this.title = title; this.subject = subject; this.type = type; this.fileName = fileName;
        this.uploadedBy = uploadedBy; this.departmentCode = departmentCode;
        this.status = "PENDING"; this.uploadedAt = LocalDateTime.now();
    }
    public Long getId(){return id;} public String getTitle(){return title;} public String getSubject(){return subject;}
    public String getType(){return type;} public String getFileName(){return fileName;} public String getUploadedBy(){return uploadedBy;}
    public String getDepartmentCode(){return departmentCode;} public String getStatus(){return status;}
    public long getDownloadCount(){return downloadCount;} public LocalDateTime getUploadedAt(){return uploadedAt;}
    public void setStatus(String status){this.status=status;} public void incrementDownloads(){this.downloadCount++;}
}
