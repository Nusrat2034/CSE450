package com.paperflow.cms.repository;

import com.paperflow.cms.domain.Assignment;
import com.paperflow.cms.domain.AssignmentStatus;
import com.paperflow.cms.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface AssignmentRepository extends JpaRepository<Assignment, UUID> {

    @Query("SELECT a FROM Assignment a JOIN FETCH a.paper WHERE a.reviewer = :reviewer AND a.status = :status")
    List<Assignment> findByReviewerAndStatus(@Param("reviewer") User reviewer, @Param("status") AssignmentStatus status);

    List<Assignment> findByPaper_Conference_Id(UUID conferenceId);

    List<Assignment> findByReviewer_Id(UUID reviewerId);
}
