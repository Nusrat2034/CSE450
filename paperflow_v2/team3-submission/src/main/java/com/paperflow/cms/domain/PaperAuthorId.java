package com.paperflow.cms.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

@Embeddable
public class PaperAuthorId implements Serializable {

    @Column(columnDefinition = "uuid")
    private UUID paperId;

    @Column(columnDefinition = "uuid")
    private UUID userId;

    public PaperAuthorId() {
    }

    public PaperAuthorId(UUID paperId, UUID userId) {
        this.paperId = paperId;
        this.userId = userId;
    }

    public UUID getPaperId() {
        return paperId;
    }

    public void setPaperId(UUID paperId) {
        this.paperId = paperId;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PaperAuthorId that = (PaperAuthorId) o;
        return Objects.equals(paperId, that.paperId) && Objects.equals(userId, that.userId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(paperId, userId);
    }
}
