package com.paperflow.common.messaging;

import java.io.Serializable;

public class UserCreatedEvent implements Serializable {
    private String userId;
    private String email;
    private String fullName;

    public UserCreatedEvent(String userId, String email, String fullName) {
        this.userId = userId;
        this.email = email;
        this.fullName = fullName;
    }

    public String getUserId() { return userId; }
    public String getEmail() { return email; }
    public String getFullName() { return fullName; }
}
