package com.paperflow.common.messaging;

import java.io.Serializable;
import java.util.UUID;

public class ReviewSubmittedEvent implements Serializable {
    private UUID reviewId;
    private UUID paperId;
    private UUID reviewerId;
    private int score;

    public ReviewSubmittedEvent() {}

    public ReviewSubmittedEvent(UUID reviewId, UUID paperId, UUID reviewerId, int score) {
        this.reviewId = reviewId;
        this.paperId = paperId;
        this.reviewerId = reviewerId;
        this.score = score;
    }

    public UUID getReviewId() { return reviewId; }
    public void setReviewId(UUID reviewId) { this.reviewId = reviewId; }
    public UUID getPaperId() { return paperId; }
    public void setPaperId(UUID paperId) { this.paperId = paperId; }
    public UUID getReviewerId() { return reviewerId; }
    public void setReviewerId(UUID reviewerId) { this.reviewerId = reviewerId; }
    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }
}
