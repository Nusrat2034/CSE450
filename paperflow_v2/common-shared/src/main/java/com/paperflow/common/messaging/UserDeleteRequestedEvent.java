package com.paperflow.common.messaging;

import java.io.Serializable;
import java.util.UUID;

public class UserDeleteRequestedEvent implements Serializable {
    private UUID userId;
    private UUID requestedBy;

    public UserDeleteRequestedEvent() {}

    public UserDeleteRequestedEvent(UUID userId, UUID requestedBy) {
        this.userId = userId;
        this.requestedBy = requestedBy;
    }

    public UUID getUserId() { return userId; }
    public void setUserId(UUID userId) { this.userId = userId; }
    public UUID getRequestedBy() { return requestedBy; }
    public void setRequestedBy(UUID requestedBy) { this.requestedBy = requestedBy; }
}
