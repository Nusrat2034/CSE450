package com.paperflow.common.messaging;

import java.io.Serializable;
import java.util.UUID;

public class UserDeletedEvent implements Serializable {
    private UUID userId;

    public UserDeletedEvent() {
    }

    public UserDeletedEvent(UUID userId) {
        this.userId = userId;
    }

    public UUID getUserId() { return userId; }
    public void setUserId(UUID userId) { this.userId = userId; }
}
