package com.paperflow.common.messaging;

import java.io.Serializable;
import java.util.UUID;

public class ConferenceDeleteRequestedEvent implements Serializable {
    private UUID conferenceId;
    private UUID requestedBy;

    public ConferenceDeleteRequestedEvent() {}

    public ConferenceDeleteRequestedEvent(UUID conferenceId, UUID requestedBy) {
        this.conferenceId = conferenceId;
        this.requestedBy = requestedBy;
    }

    public UUID getConferenceId() { return conferenceId; }
    public void setConferenceId(UUID conferenceId) { this.conferenceId = conferenceId; }
    public UUID getRequestedBy() { return requestedBy; }
    public void setRequestedBy(UUID requestedBy) { this.requestedBy = requestedBy; }
}
