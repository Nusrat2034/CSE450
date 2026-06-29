package com.paperflow.submission.events.consumers;

import com.paperflow.cms.service.PaperService;
import com.paperflow.common.messaging.ConferenceDeletedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class ConferenceDeletedConsumer {

    private static final Logger log = LoggerFactory.getLogger(ConferenceDeletedConsumer.class);

    private final PaperService paperService;

    public ConferenceDeletedConsumer(PaperService paperService) {
        this.paperService = paperService;
    }

    @RabbitListener(queues = "submission.conference.sync")
    public void onConferenceDeleted(ConferenceDeletedEvent event) {
        log.info("[submission] ConferenceDeletedEvent conferenceId={}", event.getConferenceId());
        try {
            paperService.deletePapersForConference(event.getConferenceId());
        } catch (Exception e) {
            log.warn("[submission] Failed cascade delete for conference {}: {}",
                     event.getConferenceId(), e.getMessage());
        }
    }
}
