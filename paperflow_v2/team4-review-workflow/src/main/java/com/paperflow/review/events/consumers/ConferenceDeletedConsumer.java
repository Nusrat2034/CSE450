package com.paperflow.review.events.consumers;

import com.paperflow.cms.domain.Paper;
import com.paperflow.cms.repository.AssignmentRepository;
import com.paperflow.cms.repository.ConferenceRepository;
import com.paperflow.cms.repository.PaperAuthorLocalRepository;
import com.paperflow.cms.repository.PaperRepository;
import com.paperflow.cms.repository.ReviewRepository;
import com.paperflow.common.messaging.ConferenceDeletedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Component
public class ConferenceDeletedConsumer {

    private static final Logger log = LoggerFactory.getLogger(ConferenceDeletedConsumer.class);

    private final ConferenceRepository conferenceRepository;
    private final PaperRepository paperRepository;
    private final AssignmentRepository assignmentRepository;
    private final ReviewRepository reviewRepository;
    private final PaperAuthorLocalRepository paperAuthorLocalRepository;

    public ConferenceDeletedConsumer(ConferenceRepository conferenceRepository,
                                     PaperRepository paperRepository,
                                     AssignmentRepository assignmentRepository,
                                     ReviewRepository reviewRepository,
                                     PaperAuthorLocalRepository paperAuthorLocalRepository) {
        this.conferenceRepository = conferenceRepository;
        this.paperRepository = paperRepository;
        this.assignmentRepository = assignmentRepository;
        this.reviewRepository = reviewRepository;
        this.paperAuthorLocalRepository = paperAuthorLocalRepository;
    }

    @RabbitListener(queues = "review.conference.sync")
    @Transactional
    public void onConferenceDeleted(ConferenceDeletedEvent event) {
        UUID conferenceId = event.getConferenceId();
        log.info("[review] ConferenceDeletedEvent conferenceId={}", conferenceId);

        assignmentRepository.findByPaper_Conference_Id(conferenceId)
            .forEach(a -> reviewRepository.findByAssignment_Paper_Id(a.getPaper().getId())
                                          .forEach(reviewRepository::delete));
        assignmentRepository.findByPaper_Conference_Id(conferenceId)
            .forEach(assignmentRepository::delete);

        List<Paper> papers = paperRepository.findByConferenceId(conferenceId);
        for (Paper p : papers) {
            paperAuthorLocalRepository.findByPaperId(p.getId()).forEach(paperAuthorLocalRepository::delete);
        }
        paperRepository.deleteAll(papers);
        conferenceRepository.findById(conferenceId).ifPresent(conferenceRepository::delete);
    }
}
