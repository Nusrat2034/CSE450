package com.paperflow.cms.repository;

import com.paperflow.cms.domain.Paper;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface PaperRepository extends JpaRepository<Paper, UUID> {

    @Query("SELECT p FROM Paper p JOIN FETCH p.conference WHERE p.conference.id = :conferenceId")
    List<Paper> findByConferenceId(@Param("conferenceId") UUID conferenceId);

    @Query("SELECT p FROM Paper p JOIN FETCH p.conference WHERE p.createdBy.id = :userId")
    List<Paper> findByUserId(@Param("userId") UUID userId);

    @Modifying
    @Query(value = "DELETE FROM paper_authors WHERE paper_id = :paperId", nativeQuery = true)
    void deletePaperAuthors(@Param("paperId") UUID paperId);

    @Modifying
    @Query(value = "DELETE FROM paper_contents WHERE paper_id = :paperId", nativeQuery = true)
    void deletePaperContents(@Param("paperId") UUID paperId);
}
