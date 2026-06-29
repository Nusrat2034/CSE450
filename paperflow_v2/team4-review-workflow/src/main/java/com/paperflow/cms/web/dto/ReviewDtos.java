package com.paperflow.cms.web.dto;

import java.util.List;
import java.util.UUID;

public class ReviewDtos {

    public record ManualAssignmentRequest(
        UUID paperId,
        String reviewerEmail
    ) {}

    public record ManualAssignmentResponse(
        UUID assignmentId,
        String status
    ) {}

    public record SubmitReviewRequest(
        UUID assignmentId,
        int score,
        String confidence,
        String recommendation,
        String comments
    ) {}

    public record SubmitReviewResponse(
        UUID reviewId,
        String status
    ) {}

    public record AssignmentInfo(
        String paperTitle,
        String deadline,
        String status,
        UUID assignmentId,
        UUID paperId
    ) {}

    public record PendingReviewsResponse(
        List<AssignmentInfo> assignments
    ) {}

    public record CheckStatusResponse(
        UUID paperId,
        String copyCheckerStatus,
        String selfReferralStatus
    ) {}
}
