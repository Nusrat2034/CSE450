package com.paperflow.common.messaging;

import java.io.Serializable;
import java.util.UUID;

public class UserUpdatedEvent implements Serializable {
    private UUID userId;
    private String email;
    private String fullName;
    private String affiliation;

    public UserUpdatedEvent() {
    }

    public UserUpdatedEvent(UUID userId, String email, String fullName, String affiliation) {
        this.userId = userId;
        this.email = email;
        this.fullName = fullName;
        this.affiliation = affiliation;
    }

    public UUID getUserId() { return userId; }
    public void setUserId(UUID userId) { this.userId = userId; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getAffiliation() { return affiliation; }
    public void setAffiliation(String affiliation) { this.affiliation = affiliation; }
}
