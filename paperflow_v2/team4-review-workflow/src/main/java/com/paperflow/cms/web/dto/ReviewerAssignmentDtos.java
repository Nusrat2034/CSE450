package com.paperflow.cms.web.dto;

import java.util.List;
import java.util.UUID;

public class ReviewerAssignmentDtos {

    public record InviteReviewersRequest(
        List<String> emails
    ) {}

    public record InviteReviewersResponse(
        UUID conferenceId,
        int invitedCount,
        List<UUID> invitedReviewerIds,
        String message
    ) {}

    public record AssignReviewersResponse(
        UUID conferenceId,
        int totalPapers,
        int totalAssignmentsCreated,
        String message
    ) {}

    public record ReviewerSummary(
        UUID reviewerId,
        String reviewerEmail,
        String reviewerName
    ) {}

    public record PaperAssignmentSummary(
        UUID paperId,
        String paperTitle,
        List<ReviewerSummary> reviewers
    ) {}

    public record ConferenceAssignmentsResponse(
        UUID conferenceId,
        int totalPapers,
        List<PaperAssignmentSummary> assignments
    ) {}

    public record ReviewerDashboardPaper(
        UUID conferenceId,
        String conferenceTitle,
        UUID paperId,
        String paperTitle
    ) {}

    public record ReviewerDashboardResponse(
        UUID reviewerId,
        List<ReviewerDashboardPaper> papers
    ) {}
}
