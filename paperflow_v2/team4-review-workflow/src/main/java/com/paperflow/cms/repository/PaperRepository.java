package com.paperflow.cms.repository;

import com.paperflow.cms.domain.Paper;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface PaperRepository extends JpaRepository<Paper, UUID> {

    List<Paper> findByConferenceId(UUID conferenceId);
}
