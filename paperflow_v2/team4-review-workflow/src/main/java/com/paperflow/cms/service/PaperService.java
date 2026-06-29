package com.paperflow.cms.service;

import com.paperflow.cms.domain.PaperStatus;
import com.paperflow.cms.repository.PaperRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class PaperService {

    private static final Logger log = LoggerFactory.getLogger(PaperService.class);
    private final PaperRepository paperRepository;

    public PaperService(PaperRepository paperRepository) {
        this.paperRepository = paperRepository;
    }

    @Transactional
    public void updateStatus(UUID paperId, PaperStatus status) {
        paperRepository.findById(paperId).ifPresentOrElse(paper -> {
            paper.setStatus(status);
            paperRepository.save(paper);
        }, () -> log.warn("[review] updateStatus skipped, paper not in papers_local: {}", paperId));
    }
}
