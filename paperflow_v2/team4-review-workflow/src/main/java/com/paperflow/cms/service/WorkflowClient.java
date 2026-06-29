package com.paperflow.cms.service;

import com.paperflow.cms.domain.Review;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
public class WorkflowClient {

    private static final Logger log = LoggerFactory.getLogger(WorkflowClient.class);
    private static final String WORKFLOW_URL = "http://localhost:8001/internal/workflow/reviews/submit";
    private final RestTemplate restTemplate = new RestTemplate();

    public String getSuggestedStatus(
            UUID assignmentId,
            UUID paperId,
            UUID conferenceId,
            UUID reviewerId,
            Review review) {
        try {
            Map<String, Object> body = new HashMap<>();
            body.put("assignmentId", assignmentId.toString());
            body.put("paperId", paperId.toString());
            body.put("conferenceId", conferenceId.toString());
            body.put("reviewerId", reviewerId.toString());
            body.put("score", review.getScore());
            body.put("confidence", review.getConfidence() != null ? review.getConfidence() : "MEDIUM");
            body.put("recommendation", review.getRecommendation() != null ? review.getRecommendation().name() : "REJECT");
            body.put("comments", review.getComments() != null ? review.getComments() : "");

            @SuppressWarnings("unchecked")
            ResponseEntity<Map> response = restTemplate.postForEntity(WORKFLOW_URL, body, Map.class);
            if (response.getBody() != null && response.getBody().containsKey("suggestedStatus")) {
                return (String) response.getBody().get("suggestedStatus");
            }
        } catch (Exception e) {
            log.warn("[review] WorkflowClient error: {}", e.getMessage());
        }
        return "UNDER_REVIEW";
    }
}
