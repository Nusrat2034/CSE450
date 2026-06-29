package com.paperflow.review.events.consumers;

import com.paperflow.cms.domain.Conference;
import com.paperflow.cms.domain.Paper;
import com.paperflow.cms.domain.PaperStatus;
import com.paperflow.cms.repository.AssignmentRepository;
import com.paperflow.cms.repository.ConferenceRepository;
import com.paperflow.cms.repository.PaperAuthorLocalRepository;
import com.paperflow.cms.repository.PaperRepository;
import com.paperflow.cms.repository.ReviewRepository;
import com.paperflow.common.messaging.PaperDeletedEvent;
import com.paperflow.common.messaging.PaperSubmittedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
@RabbitListener(queues = "review.paper.sync")
public class PaperSubmittedConsumer {

    private static final Logger log = LoggerFactory.getLogger(PaperSubmittedConsumer.class);

    private final PaperRepository paperRepository;
    private final ConferenceRepository conferenceRepository;
    private final AssignmentRepository assignmentRepository;
    private final ReviewRepository reviewRepository;
    private final PaperAuthorLocalRepository paperAuthorLocalRepository;

    public PaperSubmittedConsumer(PaperRepository paperRepository,
                                  ConferenceRepository conferenceRepository,
                                  AssignmentRepository assignmentRepository,
                                  ReviewRepository reviewRepository,
                                  PaperAuthorLocalRepository paperAuthorLocalRepository) {
        this.paperRepository = paperRepository;
        this.conferenceRepository = conferenceRepository;
        this.assignmentRepository = assignmentRepository;
        this.reviewRepository = reviewRepository;
        this.paperAuthorLocalRepository = paperAuthorLocalRepository;
    }

    @RabbitHandler
    @Transactional
    public void onPaperSubmitted(PaperSubmittedEvent event) {
        if (event.getPaperId() == null || event.getConferenceId() == null) {
            log.warn("[review] PaperSubmittedEvent missing required ids: {}", event);
            return;
        }

        Conference conference = conferenceRepository.findById(event.getConferenceId()).orElseGet(() -> {
            Conference c = new Conference();
            c.setId(event.getConferenceId());
            c.setTitle("Conference-" + event.getConferenceId().toString().substring(0, 8));
            return conferenceRepository.save(c);
        });

        Paper paper = paperRepository.findById(event.getPaperId()).orElseGet(Paper::new);
        paper.setId(event.getPaperId());
        paper.setTitle(event.getTitle() != null ? event.getTitle() : "");
        paper.setConference(conference);
        paper.setStatus(PaperStatus.SUBMITTED);
        paperRepository.save(paper);

        log.info("[review] Synced paper: id={} title={}", event.getPaperId(), event.getTitle());
    }

    @RabbitHandler
    @Transactional
    public void onPaperDeleted(PaperDeletedEvent event) {
        UUID paperId = event.getPaperId();
        log.info("[review] PaperDeletedEvent paperId={}", paperId);
        reviewRepository.findByAssignment_Paper_Id(paperId).forEach(reviewRepository::delete);
        assignmentRepository.findAll().stream()
            .filter(a -> a.getPaper() != null && paperId.equals(a.getPaper().getId()))
            .forEach(assignmentRepository::delete);
        paperAuthorLocalRepository.findByPaperId(paperId).forEach(paperAuthorLocalRepository::delete);
        paperRepository.findById(paperId).ifPresent(paperRepository::delete);
    }
}
