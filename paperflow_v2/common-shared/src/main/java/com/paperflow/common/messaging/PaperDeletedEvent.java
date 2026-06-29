package com.paperflow.common.messaging;

import java.io.Serializable;
import java.util.UUID;

public class PaperDeletedEvent implements Serializable {
    private UUID paperId;
    private UUID conferenceId;

    public PaperDeletedEvent() {}

    public PaperDeletedEvent(UUID paperId, UUID conferenceId) {
        this.paperId = paperId;
        this.conferenceId = conferenceId;
    }

    public UUID getPaperId() { return paperId; }
    public void setPaperId(UUID paperId) { this.paperId = paperId; }
    public UUID getConferenceId() { return conferenceId; }
    public void setConferenceId(UUID conferenceId) { this.conferenceId = conferenceId; }
}
