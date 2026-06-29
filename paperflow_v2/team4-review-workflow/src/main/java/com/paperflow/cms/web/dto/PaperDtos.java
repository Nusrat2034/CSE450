package com.paperflow.cms.web.dto;

import java.util.List;
import java.util.UUID;

public class PaperDtos {

    public record PaperSubmissionSummary(
        UUID paperId,
        String title,
        String status,
        int reviewCount,
        double averageScore
    ) {}

    public record ConferenceSubmissionsResponse(
        UUID conferenceId,
        int totalPapers,
        List<PaperSubmissionSummary> papers
    ) {}
}
