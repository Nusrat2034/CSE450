package com.paperflow.cms.repository;

import com.paperflow.cms.domain.Paper;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PaperRepository extends JpaRepository<Paper, String> {

    @Query("SELECT p FROM Paper p JOIN FETCH p.conference WHERE p.conference.id = :conferenceId")
    java.util.List<Paper> findByConferenceId(@Param("conferenceId") String conferenceId);

    @Query("SELECT p FROM Paper p JOIN FETCH p.conference WHERE p.createdBy.id = :userId")
    java.util.List<Paper> findByUserId(@Param("userId") String userId);
}
