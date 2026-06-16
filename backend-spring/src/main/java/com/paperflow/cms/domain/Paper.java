package com.paperflow.cms.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "papers")
public class Paper {

    @Id
    @Column(name = "id", nullable = false, updatable = false, length = 36)
    private String id = UUID.randomUUID().toString();

    @Column(name = "conference_id", nullable = false, length = 36)
    private String conferenceId;

    @Column(name = "created_by_user_id", length = 36)
    private String createdByUserId;

    @Column(name = "author_id", length = 36)
    private String authorId;

    @Column(name = "title", nullable = false, length = 512)
    private String title;

    @Column(name = "abstract", length = 4000)
    private String abstractText;

    @Column(name = "researchArea", length = 255)
    private String researchArea;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    private PaperStatus status = PaperStatus.SUBMITTED;

    @Column(name = "file_url", length = 1024)
    private String fileUrl;

    @Column(name = "file_path", length = 1024)
    private String filePath;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    public Paper() {}

    public String getId() { return id; }

    public String getConferenceId() { return conferenceId; }
    public void setConferenceId(String conferenceId) { this.conferenceId = conferenceId; }

    public String getCreatedByUserId() { return createdByUserId; }
    public void setCreatedByUserId(String createdByUserId) { this.createdByUserId = createdByUserId; }

    public String getAuthorId() { return authorId; }
    public void setAuthorId(String authorId) { this.authorId = authorId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getAbstractText() { return abstractText; }
    public void setAbstractText(String abstractText) { this.abstractText = abstractText; }

    public String getResearchArea() { return researchArea; }
    public void setResearchArea(String researchArea) { this.researchArea = researchArea; }

    public PaperStatus getStatus() { return status; }
    public void setStatus(PaperStatus status) { this.status = status; }

    public String getFileUrl() { return fileUrl; }
    public void setFileUrl(String fileUrl) { this.fileUrl = fileUrl; }

    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public enum Submissiontype{
        SINGLE_BLIND,
        DOUBLE_BLIND
    }
    @Enumerated(EnumType.STRING)
    @Column(name = "submission_type", length = 32)
    private Submissiontype submissionType = Submissiontype.DOUBLE_BLIND;
}