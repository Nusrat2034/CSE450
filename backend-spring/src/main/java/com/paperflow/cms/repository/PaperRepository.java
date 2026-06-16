package com.paperflow.cms.repository;

import com.paperflow.cms.domain.Paper;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PaperRepository extends JpaRepository<Paper, String> {
    List<Paper> findByConferenceId(String conferenceId);
    List<Paper> findByCreatedByUserId(String createdByUserId);
}