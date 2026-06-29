package com.paperflow.common.messaging;

import java.io.Serializable;
import java.util.UUID;

public class ConferenceDeletedEvent implements Serializable {
    private UUID conferenceId;

    public ConferenceDeletedEvent() {}

    public ConferenceDeletedEvent(UUID conferenceId) {
        this.conferenceId = conferenceId;
    }

    public UUID getConferenceId() { return conferenceId; }
    public void setConferenceId(UUID conferenceId) { this.conferenceId = conferenceId; }
}
