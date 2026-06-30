package com.paperflow.cms.service;

import com.paperflow.cms.domain.Conference;
import com.paperflow.cms.domain.ConferenceInvitation;
import com.paperflow.cms.domain.ConferenceUserRole;
import com.paperflow.cms.domain.SubmissionType;
import com.paperflow.cms.domain.User;
import com.paperflow.cms.domain.UserRole;
import com.paperflow.cms.repository.ConferenceInvitationRepository;
import com.paperflow.cms.repository.ConferenceRepository;
import com.paperflow.cms.repository.ConferenceUserRoleRepository;
import com.paperflow.cms.repository.UserRepository;
import com.paperflow.conference.events.producers.ConferenceLifecycleProducer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class ConferenceService {

    private final ConferenceRepository conferenceRepository;
    private final UserRepository userRepository;
    private final ConferenceUserRoleRepository conferenceUserRoleRepository;
    private final ConferenceInvitationRepository conferenceInvitationRepository;
    private final ConferenceLifecycleProducer conferenceLifecycleProducer;

    public ConferenceService(ConferenceRepository conferenceRepository,
                             UserRepository userRepository,
                             ConferenceUserRoleRepository conferenceUserRoleRepository,
                             ConferenceInvitationRepository conferenceInvitationRepository,
                             ConferenceLifecycleProducer conferenceLifecycleProducer) {
        this.conferenceRepository = conferenceRepository;
        this.userRepository = userRepository;
        this.conferenceUserRoleRepository = conferenceUserRoleRepository;
        this.conferenceInvitationRepository = conferenceInvitationRepository;
        this.conferenceLifecycleProducer = conferenceLifecycleProducer;
    }

    @Transactional
    public void deleteConference(UUID conferenceId) {
        Conference conference = conferenceRepository.findById(conferenceId)
            .orElseThrow(() -> new IllegalArgumentException("Conference not found: " + conferenceId));
        conferenceInvitationRepository.findByConference_Id(conferenceId)
            .forEach(conferenceInvitationRepository::delete);
        conferenceUserRoleRepository.findByConfId(conferenceId)
            .forEach(conferenceUserRoleRepository::delete);
        conferenceRepository.delete(conference);
        conferenceLifecycleProducer.publishConferenceDeleted(conferenceId);
    }

    public Conference createConference(
            UUID chairId,
            String title,
            String acronym,
            String researchArea,
            OffsetDateTime startDate,
            OffsetDateTime endDate,
            OffsetDateTime submissionDeadline,
            String venue,
            String submissionType) {

        User chair = userRepository.findById(chairId)
            .orElseThrow(() -> new IllegalArgumentException("Chair user not found. Please login again or use a valid registered account."));
        Conference c = new Conference();
        c.setChair(chair);
        c.setTitle(title);
        c.setAcronym(acronym);
        c.setResearchArea(researchArea);
        c.setStartDate(startDate);
        c.setEndDate(endDate);
        c.setSubmissionDeadline(submissionDeadline);
        c.setVenue(venue);
        c.setStatus("OPEN");

        try {
            c.setSubmissionType(SubmissionType.valueOf(submissionType));
        } catch (Exception e) {
            c.setSubmissionType(SubmissionType.DOUBLE_BLIND);
        }

        return conferenceRepository.save(c);
    }

    public Page<Conference> listConferences(int page, int limit) {
        return conferenceRepository.findAll(PageRequest.of(page - 1, limit));
    }

    public Conference getConferenceById(UUID id) {
        return conferenceRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Conference not found: " + id));
    }

    public Conference updateConferenceStatus(UUID id, String status) {
        Conference c = getConferenceById(id);
        c.setStatus(status);
        return conferenceRepository.save(c);
    }

    public ConferenceInvitation inviteUser(UUID conferenceId, String email, String role) {
        Conference conference = getConferenceById(conferenceId);
        ConferenceInvitation invitation = new ConferenceInvitation();
        invitation.setConference(conference);
        invitation.setEmail(email);
        invitation.setRole(UserRole.valueOf(role));
        invitation.setStatus("PENDING");
        return conferenceInvitationRepository.save(invitation);
    }

    public ConferenceInvitation respondToInvitation(UUID invitationId, String response) {
        if (!"ACCEPTED".equals(response) && !"DECLINED".equals(response)) {
            throw new IllegalArgumentException("Invalid response");
        }
        ConferenceInvitation invitation = conferenceInvitationRepository.findById(invitationId)
            .orElseThrow(() -> new IllegalArgumentException("Invitation not found"));
        invitation.setStatus(response);
        ConferenceInvitation saved = conferenceInvitationRepository.save(invitation);

        if ("ACCEPTED".equals(response)) {
            ConferenceUserRole userRole = new ConferenceUserRole();
            userRole.setUserId(invitation.getUser() != null ? invitation.getUser().getId() : null);
            userRole.setConfId(invitation.getConference().getId());
            userRole.setRole(invitation.getRole().name());
            userRole.setToken(UUID.randomUUID().toString());
            conferenceUserRoleRepository.save(userRole);
        }

        return saved;
    }

    public List<ConferenceInvitation> listInvitationsForConference(UUID conferenceId) {
        return conferenceInvitationRepository.findByConference_Id(conferenceId);
    }
}
