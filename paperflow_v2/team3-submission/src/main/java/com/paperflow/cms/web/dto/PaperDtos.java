package com.paperflow.cms.web.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import java.util.UUID;

public class PaperDtos {

    public record SubmitPaperRequest(
        UUID conferenceId,
        UUID userId,
        String title,
        @JsonProperty("abstract") String paperAbstract,
        List<String> authors,
        String researchArea
    ) {}

    public record SubmitPaperResponse(
        UUID paperId,
        String status
    ) {}

    public record PaperSummary(
        UUID id,
        String title,
        String status,
        String conference_name
    ) {}

    public record ListPapersResponse(
        List<PaperSummary> data,
        long total
    ) {}

    public record PaperSubmissionSummary(
        UUID paperId,
        String paperTitle,
        String status,
        int reviewerCount,
        double averageScore
    ) {}

    public record ConferenceSubmissionsResponse(
        UUID conferenceId,
        int totalPapers,
        List<PaperSubmissionSummary> papers
    ) {}

    public record PaperDetailResponse(
        UUID id,
        String title,
        String abstractText,
        String status,
        UUID conferenceId,
        String filePath
    ) {}

    public record PaperAuthorSummary(
        String authorEmail,
        String authorName,
        int position
    ) {}

    public record PaperVersionResponse(
        UUID contentId,
        int version,
        String fileUrl,
        String uploadedAt
    ) {}

    public record PaperVersionsListResponse(
        UUID paperId,
        List<PaperVersionResponse> versions
    ) {}
}
