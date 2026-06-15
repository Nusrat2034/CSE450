package com.paperflow.common.messaging;

import java.io.Serializable;

public class UserUpdatedEvent implements Serializable {
    private String userId;
    private String newFullName;

    public UserUpdatedEvent(String userId, String newFullName) {
        this.userId = userId;
        this.newFullName = newFullName;
    }

    public String getUserId() { return userId; }
    public String getNewFullName() { return newFullName; }
}
