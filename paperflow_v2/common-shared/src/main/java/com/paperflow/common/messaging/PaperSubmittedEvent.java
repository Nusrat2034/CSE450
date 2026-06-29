package com.paperflow.common.messaging;

import java.io.Serializable;
import java.util.UUID;

public class PaperSubmittedEvent implements Serializable {
    private UUID paperId;
    private String title;
    private UUID authorId;
    private UUID conferenceId;

    public PaperSubmittedEvent() {}

    public PaperSubmittedEvent(UUID paperId, String title, UUID authorId, UUID conferenceId) {
        this.paperId = paperId;
        this.title = title;
        this.authorId = authorId;
        this.conferenceId = conferenceId;
    }

    public UUID getPaperId() { return paperId; }
    public void setPaperId(UUID paperId) { this.paperId = paperId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public UUID getAuthorId() { return authorId; }
    public void setAuthorId(UUID authorId) { this.authorId = authorId; }
    public UUID getConferenceId() { return conferenceId; }
    public void setConferenceId(UUID conferenceId) { this.conferenceId = conferenceId; }
}
