package com.paperflow.cms.web;

import com.paperflow.cms.domain.Conference;
import com.paperflow.cms.domain.ConferenceInvitation;
import com.paperflow.cms.service.ConferenceService;
import com.paperflow.cms.web.dto.ConferenceDtos;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.dao.DataIntegrityViolationException;

@RestController
@RequestMapping("/paperflow/v1")
public class ConferenceController {

    private final ConferenceService conferenceService;

    public ConferenceController(ConferenceService conferenceService) {
        this.conferenceService = conferenceService;
    }

    @PostMapping("/conferences")
    public ResponseEntity<ConferenceDtos.CreateConferenceResponse> create(
        @RequestBody ConferenceDtos.CreateConferenceRequest request
    ) {
        Conference c = conferenceService.createConference(
            request.chairId(),
            request.title(),
            request.acronym(),
            request.researchArea(),
            request.startDate(),
            request.endDate(),
            request.submissionDeadline(),
            request.venue(),
            request.submissionType()
        );
        return ResponseEntity.ok(
            new ConferenceDtos.CreateConferenceResponse(
                c.getId(),
                c.getStatus() != null ? c.getStatus() : "DRAFT"
            )
        );
    }

    @org.springframework.web.bind.annotation.ExceptionHandler({IllegalArgumentException.class, DataIntegrityViolationException.class})
    public ResponseEntity<Map<String, String>> handleBadRequest(RuntimeException ex) {
        String message = ex.getMessage();
        if (ex instanceof DataIntegrityViolationException && ex.getCause() != null) {
            message = ex.getCause().getMessage();
        }
        return ResponseEntity.badRequest().body(Map.of("message", message));
    }

    @GetMapping("/conferences")
    public ResponseEntity<ConferenceDtos.ListConferencesResponse> list(
        @RequestParam(name = "status", required = false) String status,
        @RequestParam(name = "area", required = false) String area,
        @RequestParam(name = "page", defaultValue = "1") int page,
        @RequestParam(name = "limit", defaultValue = "20") int limit
    ) {
        Page<Conference> conferences = conferenceService.listConferences(page, limit);
        List<ConferenceDtos.ConferenceSummary> data = conferences.stream()
            .map(c -> new ConferenceDtos.ConferenceSummary(
                c.getId(),
                c.getTitle(),
                c.getResearchArea(),
                null
            ))
            .toList();
        ConferenceDtos.Meta meta = new ConferenceDtos.Meta(conferences.getTotalElements());
        return ResponseEntity.ok(new ConferenceDtos.ListConferencesResponse(data, meta));
    }

    @GetMapping("/conferences/{id}")
    public ResponseEntity<ConferenceDtos.ConferenceDetailResponse> get(@PathVariable UUID id) {
        Conference c = conferenceService.getConferenceById(id);
        return ResponseEntity.ok(new ConferenceDtos.ConferenceDetailResponse(
            c.getId(),
            c.getTitle(),
            c.getAcronym(),
            c.getResearchArea(),
            c.getVenue(),
            c.getStatus(),
            c.getSubmissionType() != null ? c.getSubmissionType().name() : null,
            c.getChair() != null ? c.getChair().getId() : null,
            c.getSubmissionDeadline() != null ? c.getSubmissionDeadline().toString() : null,
            c.getStartDate() != null ? c.getStartDate().toString() : null,
            c.getEndDate() != null ? c.getEndDate().toString() : null
        ));
    }

    @DeleteMapping("/conferences/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        conferenceService.deleteConference(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/conferences/{id}/status")
    public ResponseEntity<ConferenceDtos.CreateConferenceResponse> updateStatus(
        @PathVariable UUID id,
        @RequestBody ConferenceDtos.UpdateStatusRequest request
    ) {
        Conference c = conferenceService.updateConferenceStatus(id, request.status());
        return ResponseEntity.ok(new ConferenceDtos.CreateConferenceResponse(c.getId(), c.getStatus()));
    }

    @PostMapping("/conferences/{id}/invitations")
    public ResponseEntity<ConferenceDtos.InviteResponse> invite(
        @PathVariable UUID id,
        @RequestBody ConferenceDtos.InviteRequest request
    ) {
        ConferenceInvitation invitation =
            conferenceService.inviteUser(id, request.email(), request.role());
        return ResponseEntity.ok(
            new ConferenceDtos.InviteResponse(invitation.getId(), invitation.getStatus()));
    }

    @PostMapping("/conferences/{id}/invitations/{invitationId}/respond")
    public ResponseEntity<ConferenceDtos.InviteResponse> respond(
        @PathVariable UUID id,
        @PathVariable UUID invitationId,
        @RequestBody ConferenceDtos.RespondInvitationRequest request
    ) {
        ConferenceInvitation invitation =
            conferenceService.respondToInvitation(invitationId, request.response());
        return ResponseEntity.ok(
            new ConferenceDtos.InviteResponse(invitation.getId(), invitation.getStatus()));
    }

    @GetMapping("/conferences/{id}/invitations")
    public ResponseEntity<List<ConferenceDtos.InvitationSummary>> listInvitations(
        @PathVariable UUID id
    ) {
        List<ConferenceDtos.InvitationSummary> data =
            conferenceService.listInvitationsForConference(id).stream()
                .map(inv -> new ConferenceDtos.InvitationSummary(
                    inv.getId(),
                    inv.getEmail(),
                    inv.getRole() != null ? inv.getRole().name() : null,
                    inv.getStatus()
                ))
                .toList();
        return ResponseEntity.ok(data);
    }
}
