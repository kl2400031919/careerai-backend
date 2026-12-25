
package com.careerai.dto;

import java.time.LocalDateTime;

import com.careerai.entity.Resume;

public class ResumeResponse {

    private Long id;
    private String fileName;
    private LocalDateTime uploadDate;
    private Long userId;
    private String userName;

    public ResumeResponse(Resume resume) {

        this.id = resume.getId();
        this.fileName = resume.getFileName();
        this.uploadDate = resume.getUploadDate();
        this.userId = resume.getUser().getId();
        this.userName = resume.getUser().getName();
    }

    public Long getId() {
        return id;
    }

    public String getFileName() {
        return fileName;
    }

    public LocalDateTime getUploadDate() {
        return uploadDate;
    }

    public Long getUserId() {
        return userId;
    }

    public String getUserName() {
        return userName;
    }
}
