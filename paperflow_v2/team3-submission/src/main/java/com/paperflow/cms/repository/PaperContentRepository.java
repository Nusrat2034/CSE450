package com.paperflow.cms.repository;

import com.paperflow.cms.domain.PaperContent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PaperContentRepository extends JpaRepository<PaperContent, UUID> {

    List<PaperContent> findByPaper_IdOrderByVersionAsc(UUID paperId);

    Optional<PaperContent> findTopByPaper_IdOrderByVersionDesc(UUID paperId);
}
