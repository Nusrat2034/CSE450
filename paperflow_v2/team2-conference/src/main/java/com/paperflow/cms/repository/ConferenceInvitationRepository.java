package com.paperflow.cms.repository;

import com.paperflow.cms.domain.ConferenceInvitation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface ConferenceInvitationRepository extends JpaRepository<ConferenceInvitation, UUID> {

    @Query("SELECT ci FROM ConferenceInvitation ci WHERE ci.conference.id = :conferenceId AND ci.user IS NOT NULL")
    List<ConferenceInvitation> findAcceptedByConferenceId(@Param("conferenceId") UUID conferenceId);

    boolean existsByConference_IdAndUser_Id(UUID conferenceId, UUID userId);

    List<ConferenceInvitation> findByConference_Id(UUID conferenceId);
}
