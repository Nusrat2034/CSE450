package com.paperflow.cms.service;

import com.paperflow.cms.domain.Assignment;
import com.paperflow.cms.domain.AssignmentStatus;
import com.paperflow.cms.domain.Conference;
import com.paperflow.cms.domain.Paper;
import com.paperflow.cms.domain.PaperStatus;
import com.paperflow.cms.domain.Review;
import com.paperflow.cms.domain.User;
import com.paperflow.cms.repository.AssignmentRepository;
import com.paperflow.cms.repository.ConferenceInvitationRepository;
import com.paperflow.cms.repository.ConferenceRepository;
import com.paperflow.cms.repository.PaperRepository;
import com.paperflow.cms.repository.ReviewRepository;
import com.paperflow.cms.repository.UserRepository;
import com.paperflow.cms.web.dto.ReviewerAssignmentDtos;
import com.paperflow.review.events.producers.ReviewSubmittedProducer;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AssignmentService {

    private final AssignmentRepository assignmentRepository;
    private final PaperRepository paperRepository;
    private final UserRepository userRepository;
    private final ReviewRepository reviewRepository;
    private final ConferenceRepository conferenceRepository;
    private final ConferenceInvitationRepository conferenceInvitationRepository;
    private final WorkflowClient workflowClient;
    private final PaperService paperService;
    private final ReviewSubmittedProducer reviewSubmittedProducer;

    private final Random random = new Random();

    public AssignmentService(
        AssignmentRepository assignmentRepository,
        PaperRepository paperRepository,
        UserRepository userRepository,
        ReviewRepository reviewRepository,
        ConferenceRepository conferenceRepository,
        ConferenceInvitationRepository conferenceInvitationRepository,
        WorkflowClient workflowClient,
        PaperService paperService,
        ReviewSubmittedProducer reviewSubmittedProducer
    ) {
        this.assignmentRepository = assignmentRepository;
        this.paperRepository = paperRepository;
        this.userRepository = userRepository;
        this.reviewRepository = reviewRepository;
        this.conferenceRepository = conferenceRepository;
        this.conferenceInvitationRepository = conferenceInvitationRepository;
        this.workflowClient = workflowClient;
        this.paperService = paperService;
        this.reviewSubmittedProducer = reviewSubmittedProducer;
    }

    public Assignment createManualAssignment(UUID paperId, String reviewerEmail) {
        Paper paper = paperRepository.findById(paperId)
            .orElseThrow(() -> new IllegalArgumentException("Paper not found"));
        User reviewer = userRepository.findByEmail(reviewerEmail)
            .orElseThrow(() -> new IllegalArgumentException("Reviewer email not found"));

        Assignment assignment = new Assignment();
        assignment.setPaper(paper);
        assignment.setReviewer(reviewer);
        assignment.setStatus(AssignmentStatus.ASSIGNED);
        return assignmentRepository.save(assignment);
    }

    @Transactional(readOnly = true)
    public List<Assignment> pendingAssignmentsForReviewer(UUID reviewerId) {
        User reviewer = userRepository.findById(reviewerId)
            .orElseThrow(() -> new IllegalArgumentException("Reviewer not found"));
        return assignmentRepository.findByReviewerAndStatus(reviewer, AssignmentStatus.ASSIGNED);
    }

    @Transactional
    public Review submitReview(UUID assignmentId,
                               int score,
                               String confidence,
                               String recommendation,
                               String comments) {
        Assignment assignment = assignmentRepository.findById(assignmentId)
            .orElseThrow(() -> new IllegalArgumentException("Assignment not found"));

        Review review = new Review();
        review.setAssignment(assignment);
        review.setScore(score);
        review.setConfidence(confidence);
        review.setComments(comments);
        if ("ACCEPT".equalsIgnoreCase(recommendation)) {
            review.setRecommendation(com.paperflow.cms.domain.DecisionRecommendation.ACCEPT);
        } else if ("REVISE".equalsIgnoreCase(recommendation)) {
            review.setRecommendation(com.paperflow.cms.domain.DecisionRecommendation.REVISE);
        } else {
            review.setRecommendation(com.paperflow.cms.domain.DecisionRecommendation.REJECT);
        }

        Review saved = reviewRepository.save(review);

        assignment.setStatus(AssignmentStatus.REVIEW_SUBMITTED);
        assignmentRepository.save(assignment);

        String suggestedStatus = workflowClient.getSuggestedStatus(
            assignment.getId(),
            assignment.getPaper().getId(),
            assignment.getPaper().getConference().getId(),
            assignment.getReviewer().getId(),
            saved
        );

        if ("ACCEPTED".equalsIgnoreCase(suggestedStatus)) {
            paperService.updateStatus(assignment.getPaper().getId(), PaperStatus.ACCEPTED);
        } else if ("REJECTED".equalsIgnoreCase(suggestedStatus)) {
            paperService.updateStatus(assignment.getPaper().getId(), PaperStatus.REJECTED);
        } else if ("REVISION_REQUIRED".equalsIgnoreCase(suggestedStatus)) {
            paperService.updateStatus(assignment.getPaper().getId(), PaperStatus.REVISION_REQUIRED);
        } else {
            paperService.updateStatus(assignment.getPaper().getId(), PaperStatus.UNDER_REVIEW);
        }

        reviewSubmittedProducer.sendReviewSubmittedEvent(
            saved.getId(),
            assignment.getPaper().getId(),
            assignment.getReviewer().getId(),
            saved.getScore()
        );

        return saved;
    }

    @Transactional
    public ReviewerAssignmentDtos.InviteReviewersResponse inviteReviewers(
        UUID conferenceId,
        List<String> emails
    ) {
        Conference conference = ensureConferenceExists(conferenceId);

        List<String> sanitizedEmails = emails == null
            ? List.of()
            : emails.stream().filter(Objects::nonNull).map(String::trim).filter(s -> !s.isEmpty()).toList();

        if (sanitizedEmails.isEmpty()) {
            throw new IllegalArgumentException("At least one reviewer email is required");
        }

        List<User> invitedUsers = new ArrayList<>();
        List<String> missingEmails = new ArrayList<>();

        for (String email : sanitizedEmails) {
            userRepository.findByEmail(email).ifPresentOrElse(invitedUsers::add, () -> missingEmails.add(email));
        }

        if (!missingEmails.isEmpty()) {
            throw new IllegalArgumentException("These emails do not exist: " + String.join(", ", missingEmails));
        }

        for (User user : invitedUsers) {
            if (!conferenceInvitationRepository.existsByConference_IdAndUser_Id(conferenceId, user.getId())) {
                com.paperflow.cms.domain.ConferenceInvitation invitation = new com.paperflow.cms.domain.ConferenceInvitation();
                invitation.setConference(conference);
                invitation.setUser(user);
                invitation.setEmail(user.getEmail());
                invitation.setRole(com.paperflow.cms.domain.UserRole.REVIEWER);
                invitation.setStatus("INVITED");
                conferenceInvitationRepository.save(invitation);
            }
        }

        return new ReviewerAssignmentDtos.InviteReviewersResponse(
            conferenceId,
            invitedUsers.size(),
            invitedUsers.stream().map(User::getId).toList(),
            "Invitations verified successfully"
        );
    }

    @Transactional
    public ReviewerAssignmentDtos.AssignReviewersResponse assignReviewers(UUID conferenceId) {
        ensureConferenceExists(conferenceId);
        List<Paper> papers = paperRepository.findByConferenceId(conferenceId);
        if (papers.isEmpty()) {
            throw new IllegalArgumentException("No papers found for conference");
        }

        List<com.paperflow.cms.domain.ConferenceInvitation> invitations =
            conferenceInvitationRepository.findAcceptedByConferenceId(conferenceId);
        if (invitations.isEmpty()) {
            throw new IllegalStateException("No invited reviewers found for conference");
        }

        List<User> invitedUsers = invitations.stream()
            .map(com.paperflow.cms.domain.ConferenceInvitation::getUser)
            .toList();

        int created = 0;
        for (Paper paper : papers) {
            User selectedReviewer = invitedUsers.get(random.nextInt(invitedUsers.size()));
            Assignment assignment = new Assignment();
            assignment.setPaper(paper);
            assignment.setReviewer(selectedReviewer);
            assignment.setStatus(AssignmentStatus.ASSIGNED);
            assignmentRepository.save(assignment);
            created++;
        }

        return new ReviewerAssignmentDtos.AssignReviewersResponse(
            conferenceId,
            papers.size(),
            created,
            "Reviewer assignment completed"
        );
    }

    @Transactional(readOnly = true)
    public ReviewerAssignmentDtos.ConferenceAssignmentsResponse conferenceAssignments(UUID conferenceId) {
        ensureConferenceExists(conferenceId);
        List<Paper> papers = paperRepository.findByConferenceId(conferenceId);
        List<Assignment> assignments = assignmentRepository.findByPaper_Conference_Id(conferenceId);

        Map<UUID, List<ReviewerAssignmentDtos.ReviewerSummary>> reviewersByPaperId = new LinkedHashMap<>();
        for (Assignment assignment : assignments) {
            UUID paperId = assignment.getPaper().getId();
            reviewersByPaperId.computeIfAbsent(paperId, ignored -> new ArrayList<>())
                .add(new ReviewerAssignmentDtos.ReviewerSummary(
                    assignment.getReviewer().getId(),
                    assignment.getReviewer().getEmail(),
                    assignment.getReviewer().getFullName()
                ));
        }

        List<ReviewerAssignmentDtos.PaperAssignmentSummary> result = papers.stream()
            .map(paper -> new ReviewerAssignmentDtos.PaperAssignmentSummary(
                paper.getId(),
                paper.getTitle(),
                reviewersByPaperId.getOrDefault(paper.getId(), List.of())
            ))
            .toList();

        return new ReviewerAssignmentDtos.ConferenceAssignmentsResponse(
            conferenceId,
            papers.size(),
            result
        );
    }

    @Transactional(readOnly = true)
    public ReviewerAssignmentDtos.ReviewerDashboardResponse reviewerDashboard(UUID userId) {
        User reviewer = userRepository.findById(userId)
            .orElseThrow(() -> new IllegalArgumentException("Reviewer not found"));

        List<Assignment> assignments = assignmentRepository.findByReviewer_Id(userId);
        Collection<ReviewerAssignmentDtos.ReviewerDashboardPaper> papers = assignments.stream()
            .map(a -> new ReviewerAssignmentDtos.ReviewerDashboardPaper(
                a.getPaper().getConference().getId(),
                a.getPaper().getConference().getTitle(),
                a.getPaper().getId(),
                a.getPaper().getTitle()
            ))
            .collect(
                LinkedHashSet::new,
                LinkedHashSet::add,
                LinkedHashSet::addAll
            );

        return new ReviewerAssignmentDtos.ReviewerDashboardResponse(
            reviewer.getId(),
            new ArrayList<>(papers)
        );
    }

    @Transactional(readOnly = true)
    public com.paperflow.cms.web.dto.PaperDtos.ConferenceSubmissionsResponse conferenceSubmissionStats(
        UUID conferenceId
    ) {
        ensureConferenceExists(conferenceId);
        List<Paper> papers = paperRepository.findByConferenceId(conferenceId);

        List<com.paperflow.cms.web.dto.PaperDtos.PaperSubmissionSummary> result = papers.stream()
            .map(paper -> {
                List<com.paperflow.cms.domain.Review> reviews =
                    reviewRepository.findByAssignment_Paper_Id(paper.getId());
                double avg = reviews.isEmpty() ? 0.0
                    : reviews.stream().mapToInt(com.paperflow.cms.domain.Review::getScore).average().orElse(0.0);
                return new com.paperflow.cms.web.dto.PaperDtos.PaperSubmissionSummary(
                    paper.getId(),
                    paper.getTitle(),
                    paper.getStatus().name(),
                    reviews.size(),
                    Math.round(avg * 10.0) / 10.0
                );
            })
            .toList();

        return new com.paperflow.cms.web.dto.PaperDtos.ConferenceSubmissionsResponse(
            conferenceId,
            papers.size(),
            result
        );
    }

    private Conference ensureConferenceExists(UUID conferenceId) {
        return conferenceRepository.findById(conferenceId)
            .orElseThrow(() -> new IllegalArgumentException("Conference not found"));
    }
}
