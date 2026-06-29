package com.paperflow.cms.repository;

import com.paperflow.cms.domain.PaperAuthorLocal;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface PaperAuthorLocalRepository extends JpaRepository<PaperAuthorLocal, UUID> {

    List<PaperAuthorLocal> findByPaperId(UUID paperId);

    List<PaperAuthorLocal> findByAuthorId(UUID authorId);
}
