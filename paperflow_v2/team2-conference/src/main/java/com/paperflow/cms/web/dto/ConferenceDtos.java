package com.paperflow.cms.web.dto;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public class ConferenceDtos {

    public record CreateConferenceRequest(
        UUID chairId,
        String title,
        String acronym,
        String researchArea,
        OffsetDateTime startDate,
        OffsetDateTime endDate,
        OffsetDateTime submissionDeadline,
        String venue,
        String submissionType
    ) {}

    public record CreateConferenceResponse(
        UUID conferenceId,
        String status
    ) {}

    public record ConferenceSummary(
        UUID id,
        String title,
        String researchArea,
        String bannerUrl
    ) {}

    public record Meta(long total) {}

    public record ListConferencesResponse(
        List<ConferenceSummary> data,
        Meta meta
    ) {}

    public record ConferenceDetailResponse(
        UUID id,
        String title,
        String acronym,
        String researchArea,
        String venue,
        String status,
        String submissionType,
        UUID chairId,
        String submissionDeadline,
        String startDate,
        String endDate
    ) {}

    public record InviteRequest(
        String email,
        String role
    ) {}

    public record InviteResponse(
        UUID invitationId,
        String status
    ) {}

    public record UpdateStatusRequest(
        String status
    ) {}

    public record RespondInvitationRequest(
        String response
    ) {}

    public record InvitationSummary(
        UUID id,
        String email,
        String role,
        String status
    ) {}
}
